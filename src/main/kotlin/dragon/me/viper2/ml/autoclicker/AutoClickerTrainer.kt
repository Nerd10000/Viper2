package dragon.me.viper2.ml.autoclicker

import dragon.me.viper2.features.autoclicker.AutoClickerFeatureSchema
import dragon.me.viper2.features.autoclicker.AutoClickerFeatures
import dragon.me.viper2.features.autoclicker.AutoClickerLabel
import dragon.me.viper2.features.autoclicker.AutoClickerTrainingSample
import dragon.me.viper2.ml.reports.ConfusionMatrix
import dragon.me.viper2.ml.reports.DatasetInfo
import dragon.me.viper2.ml.reports.FeatureCorrelation
import dragon.me.viper2.ml.reports.FeatureDistribution
import dragon.me.viper2.ml.reports.FeatureImportance
import dragon.me.viper2.ml.reports.HtmlReportWriter
import dragon.me.viper2.ml.reports.Point
import dragon.me.viper2.ml.reports.PredictionDistribution
import dragon.me.viper2.ml.reports.TrainingMetrics
import dragon.me.viper2.ml.reports.TrainingReport
import smile.classification.RandomForest
import smile.data.DataFrame
import smile.data.formula.Formula
import smile.validation.metric.AUC
import smile.validation.metric.Accuracy
import smile.validation.metric.FScore
import smile.validation.metric.Precision
import smile.validation.metric.Recall
import java.io.ObjectOutputStream
import java.nio.file.Files
import java.nio.file.Path
import kotlin.time.Clock

object AutoClickerTrainer {

    @JvmStatic
    fun main(args: Array<String>) {

        val root = Path.of(System.getProperty("user.home"), ".viper")
        val models = root.resolve("models")
        val samples = AutoClickerDatasetLoader().load(root)

        val shuffled = samples.shuffled()
        val trainSize = (shuffled.size * 0.6).toInt()

        val trainSamples = shuffled.take(trainSize)
        val testSamples = shuffled.drop(trainSize)

        val trainOf = createDataFrame(trainSamples)
        val testOf = createDataFrame(testSamples)

        val start = Clock.System.now()
        val model = RandomForest.fit(Formula.lhs("label"), trainOf)

        val actual = testSamples.map {
            if (it.label == AutoClickerLabel.LEGIT) 0 else 1
        }.toIntArray()

        Files.createDirectories(models)

        val predicted = model.predict(testOf)

        println("Total: ${samples.size}")
        println("Train: ${trainSamples.size}")
        println("Test: ${testSamples.size}")

        println("Legit: ${samples.count { it.label == AutoClickerLabel.LEGIT }}")
        println("Cheat: ${samples.count { it.label == AutoClickerLabel.CHEAT }}")
        println("Predicted: ${predicted.contentToString()}")
        println("Actual: ${actual.contentToString()}")

        val accuracy = Accuracy.of(actual, predicted)
        println("Accuracy: ${accuracy * 100} (Raw: $accuracy)")

        val precision = Precision.of(actual, predicted)
        println("Precision: ${precision * 100} (raw: $precision)")

        val recall = Recall.of(actual, predicted)
        println("Recall: $recall")



        val modelFile = models.resolve("autoclicker-v1.model")
        ObjectOutputStream(Files.newOutputStream(modelFile)).use { output ->
            output.writeObject(model)
        }

        val featureNames = AutoClickerFeatures::class.java.declaredFields
            .map { it.name }
            .toTypedArray()

        val datasetInfo = DatasetInfo(
            samples.count(),
            samples.count { it.label == AutoClickerLabel.LEGIT },
            samples.count { it.label == AutoClickerLabel.CHEAT },
            featureNames.size
        )

        val posteriori = DoubleArray(2)
        val probabilities = DoubleArray(testOf.nrow()) { i ->
            model.predict(testOf.get(i), posteriori)
            posteriori[1]
        }

        // Generate ROC and Precision-Recall curve points from raw prediction probabilities
        val (rocPoints, prPoints) = calculateCurves(actual, probabilities, steps = 100)

        var tp = 0 // True Positive: Actual Cheat, Predicted Cheat
        var fp = 0 // False Positive: Actual Legit, Predicted Cheat
        var tn = 0 // True Negative: Actual Legit, Predicted Legit
        var fn = 0 // False Negative: Actual Cheat, Predicted Legit

        for (i in actual.indices) {
            val act = actual[i]
            val pred = predicted[i]

            if (act == 1 && pred == 1) tp++
            else if (act == 0 && pred == 1) fp++
            else if (act == 0 && pred == 0) tn++
            else if (act == 1 && pred == 0) fn++
        }

        val confusionMatrix = ConfusionMatrix(
            trueNegative = tn,
            truePositive = tp,
            falseNegative = fn,
            falsePositive = fp
        )


        val metrics = TrainingMetrics(
            accuracy = accuracy,
            precision = precision,
            recall = recall,
            f1 = FScore.F1.score(actual, predicted),
            rocAuc = AUC.of(actual, probabilities),
            rocPoints = rocPoints,
            prPoints = prPoints,
            confusionMatrix = confusionMatrix
        )

        val importance = model.importance()
        val sortedPairs = featureNames.zip(importance.toTypedArray())
            .sortedByDescending { it.second }

        val features = sortedPairs.map { (name, importanceValue) ->
            FeatureImportance(
                name = name,
                importance = importanceValue
            )
        }

        val finishedAt = Clock.System.now()


        val legitConfidences = mutableListOf<Double>()
        val cheatConfidences = mutableListOf<Double>()

        for (i in actual.indices) {
            val cheatProb = probabilities[i]
            if (actual[i] == 0) {
                legitConfidences.add(cheatProb)
            } else {
                cheatConfidences.add(cheatProb)
            }
        }

        val predictionDistribution = PredictionDistribution(
            legit = legitConfidences,
            cheat = cheatConfidences
        )


        val featureDistributions = featureNames.mapIndexed { featureIndex, name ->
            val legitValues = mutableListOf<Double>()
            val cheatValues = mutableListOf<Double>()

            testSamples.forEachIndexed { i, sample ->
                val featureVal = when (name) {
                    "cps" -> sample.features.cps
                    "meanInterval" -> sample.features.meanInterval
                    "intervalStd" -> sample.features.intervalStd
                    "intervalVariance" -> sample.features.intervalVariance
                    "maxInterval" -> sample.features.maxInterval.toDouble()
                    "lag1Autocorrelation" -> sample.features.lag1Autocorrelation
                    "entropy" -> sample.features.entropy
                    "medianInterval" -> sample.features.medianInterval
                    "skewness" -> sample.features.skewness
                    "kurtosisInterval" -> sample.features.kurtosisInterval
                    "coefficientOfVariance" -> sample.features.coefficientOfVariance
                    "quantizaton_1ms" -> sample.features.quantizaton_1ms
                    "quantizaton_2ms" -> sample.features.quantizaton_2ms
                    "quantizaton_5ms" -> sample.features.quantizaton_5ms
                    else -> 0.0
                }

                if (actual[i] == 0) {
                    legitValues.add(featureVal)
                } else {
                    cheatValues.add(featureVal)
                }
            }

            FeatureDistribution(
                name = name,
                legit = legitValues,
                cheat = cheatValues
            )
        }

        val featureValuesMap = featureNames.associateWith { name ->
            testSamples.map { sample ->
                when (name) {
                    "cps" -> sample.features.cps
                    "meanInterval" -> sample.features.meanInterval
                    "intervalStd" -> sample.features.intervalStd
                    "intervalVariance" -> sample.features.intervalVariance
                    "maxInterval" -> sample.features.maxInterval.toDouble()
                    "lag1Autocorrelation" -> sample.features.lag1Autocorrelation
                    "entropy" -> sample.features.entropy
                    "medianInterval" -> sample.features.medianInterval
                    "skewness" -> sample.features.skewness
                    "kurtosisInterval" -> sample.features.kurtosisInterval
                    "coefficientOfVariance" -> sample.features.coefficientOfVariance
                    "quantizaton_1ms" -> sample.features.quantizaton_1ms
                    "quantizaton_2ms" -> sample.features.quantizaton_2ms
                    "quantizaton_5ms" -> sample.features.quantizaton_5ms
                    else -> 0.0
                }
            }.toDoubleArray()
        }

        val correlations = mutableListOf<FeatureCorrelation>()

        for (i in featureNames.indices) {
            for (j in featureNames.indices) {
                val f1 = featureNames[i]
                val f2 = featureNames[j]
                val v1 = featureValuesMap[f1]!!
                val v2 = featureValuesMap[f2]!!

                val corrVal = calculatePearsonCorrelation(v1, v2)
                correlations.add(FeatureCorrelation(f1, f2, corrVal))
            }
        }


        val report = TrainingReport(
            modelName = "autoclicker",
            modelVersion = "v1",
            algorithm = "RandomForest",
            start = start,
            end = finishedAt,
            duration = finishedAt.minus(start),
            dataset = datasetInfo,
            metrics = metrics,
            features = features,
            featureDistributions = featureDistributions,
            predictionDistribution = predictionDistribution,
            correlations = correlations // Attach correlations list here
        )

        HtmlReportWriter().write(report, root.resolve("reports"))

        println("The training has finished! You can check the results here: .viper/reports/${report.modelName}-${report.modelVersion}-report.html")
    }



    private fun calculateCurves(
        actual: IntArray,
        probabilities: DoubleArray,
        steps: Int = 100
    ): Pair<List<Point>, List<Point>> {
        val rocPoints = mutableListOf<Point>()
        val prPoints = mutableListOf<Point>()

        val totalPositives = actual.count { it == 1 }
        val totalNegatives = actual.count { it == 0 }

        if (totalPositives == 0 || totalNegatives == 0) {
            return Pair(emptyList(), emptyList())
        }

        rocPoints.add(Point(x = 0.0, y = 0.0))
        prPoints.add(Point(x = 0.0, y = 1.0))

        for (i in steps downTo 0) {
            val threshold = i.toDouble() / steps

            var tp = 0
            var fp = 0

            for (j in actual.indices) {
                val predictedPositive = probabilities[j] >= threshold
                val isActuallyPositive = actual[j] == 1

                if (predictedPositive && isActuallyPositive) tp++
                else if (predictedPositive && !isActuallyPositive) fp++
            }

            val fpr = fp.toDouble() / totalNegatives
            val tpr = tp.toDouble() / totalPositives
            rocPoints.add(Point(x = fpr, y = tpr))

            val precision = if (tp + fp > 0) tp.toDouble() / (tp + fp) else 1.0
            val recall = tpr
            prPoints.add(Point(x = recall, y = precision))
        }

        return Pair(rocPoints, prPoints)
    }

    private fun createDataFrame(
        samples: List<AutoClickerTrainingSample>
    ): DataFrame {
        val features = samples.map {
            doubleArrayOf(
                it.features.cps,
                it.features.meanInterval,
                it.features.intervalStd,
                it.features.intervalVariance,
                it.features.maxInterval.toDouble(),
                it.features.lag1Autocorrelation,
                it.features.entropy,
                it.features.medianInterval,
                it.features.skewness,
                it.features.kurtosisInterval,
                it.features.coefficientOfVariance,
                it.features.quantizaton_1ms,
                it.features.quantizaton_2ms,
                it.features.quantizaton_5ms,
            )
        }.toTypedArray()

        val labels = samples.map {
            intArrayOf(if (it.label == AutoClickerLabel.LEGIT) 0 else 1)
        }.toTypedArray()

        val featureDf = DataFrame.of(
            features,
            "cps",
            "meanInterval",
            "intervalStd",
            "intervalVariance",
            "maxInterval",
            "lag1Autocorrelation",
            "entropy",
            "medianInterval",
            "skewness",
            "kurtosisInterval",
            "coefficientOfVariation",
            "quantizaton_1ms",
            "quantizaton_2ms",
            "quantizaton_5ms",

        )

        val labelDf = DataFrame.of(
            labels,
            "label"
        )

        return featureDf.merge(labelDf)
    }

    private fun calculatePearsonCorrelation(x: DoubleArray, y: DoubleArray): Double {
        if (x.size != y.size || x.isEmpty()) return 0.0

        val meanX = x.average()
        val meanY = y.average()

        var num = 0.0
        var denX = 0.0
        var denY = 0.0

        for (i in x.indices) {
            val diffX = x[i] - meanX
            val diffY = y[i] - meanY
            num += diffX * diffY
            denX += diffX * diffX
            denY += diffY * diffY
        }

        val den = kotlin.math.sqrt(denX * denY)
        return if (den == 0.0) 0.0 else (num / den).coerceIn(-1.0, 1.0)
    }
}