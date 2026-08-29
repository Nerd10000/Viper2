package dragon.me.viper2.ml

import dragon.me.viper2.features.autoclicker.AutoClickerFeatures
import dragon.me.viper2.features.autoclicker.AutoClickerLabel
import dragon.me.viper2.features.autoclicker.AutoClickerTrainingSample
import smile.classification.RandomForest
import smile.data.DataFrame
import smile.data.formula.Formula
import smile.data.vector.DoubleVector
import smile.data.vector.IntVector
import smile.validation.metric.Accuracy
import smile.validation.metric.Precision
import smile.validation.metric.Recall
import java.io.ObjectOutputStream
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.Path

object AutoClickerTrainer {

    @JvmStatic
    fun main(args: Array<String>){

        val root = Path.of(System.getProperty("user.home"), ".viper")

        val models = root.resolve("models")

        val samples = AutoClickerDatasetLoader().load(root)



        val y = samples.map { if (it.label == AutoClickerLabel.LEGIT) 0 else 1
        }.toIntArray()


        val shuffled = samples.shuffled()
        val trainSize = (shuffled.size * 0.6).toInt()

        val trainSamples = shuffled.take(trainSize)
        val testSamples = shuffled.drop(trainSize)

        val trainOf = createDataFrame(trainSamples)
        val testOf = createDataFrame(testSamples)

        val model = RandomForest.fit(Formula.lhs("label"), trainOf)

        val posteriors = DoubleArray(2)
        val cheatThreshold: Double = 0.8



        val actual = testSamples.map {
            if (it.label == AutoClickerLabel.LEGIT) 0 else 1
        }.toIntArray()

        Files.createDirectories(models)

        val predicted = model.predict(testOf)

        println("Total: ${samples.size}")
        println("Train: ${trainSamples.size}")
        println("Test: ${testSamples.size}")

        println(
            "Legit: ${
                samples.count { it.label == AutoClickerLabel.LEGIT }
            }"
        )

        println(
            "Cheat: ${
                samples.count { it.label == AutoClickerLabel.CHEAT }
            }"
        )
        println("Predicted: ${predicted.contentToString()}")
        println("Actual: ${actual.contentToString()}")

        val accuracy = Accuracy.of(actual,predicted)

        println("Accuracy: ${accuracy * 100} (Raw: $accuracy)")

        val precision = Precision.of(actual, predicted)

        println("Precision: ${precision * 100} (raw: $precision)")

        val recall = Recall.of(actual, predicted)

        println("Recall: $recall" )

        predicted.forEachIndexed { i, pred ->

            if (pred != actual[i]) {

                val f = testSamples[i].features

                println("==========")
                println("Actual: ${actual[i]}  Predicted: $pred")
                println("CPS: ${f.cps}")
                println("Mean: ${f.meanInterval}")
                println("Std: ${f.intervalStd}")
                println("Variance: ${f.intervalVariance}")
                println("Entropy: ${f.entropy}")
                println("Lag1Autocorrelation: ${f.lag1Autocorrelation}")
            }
        }

        val modelFile = models.resolve("autoclicker-v1.model")

        ObjectOutputStream(Files.newOutputStream(modelFile)).use {
            output -> output.writeObject(model)

        }
        val featureNames = AutoClickerFeatures::class.java.declaredFields
            .map { it.name }
            .toTypedArray()
        featureNames.forEach { println(it) }



        AutoClickerModelPlotter.plotModelEvaluation(
            model = model,
            testOf = testOf,
            actual = actual,
            predicted = predicted,
            featureNames = featureNames
        )
        AutoClickerPlotter.plotAll(samples)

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
                it.features.entropy
            )
        }.toTypedArray()

        val labels = samples.map {
            intArrayOf(
                if (it.label == AutoClickerLabel.LEGIT) 0 else 1
            )
        }.toTypedArray()

        val featureDf = DataFrame.of(
            features,
            "cps",
            "meanInterval",
            "intervalStd",
            "intervalVariance",
            "maxInterval",
            "lag1Autocorrelation",
            "entropy"
        )

        val labelDf = DataFrame.of(
            labels,
            "label"
        )

        return featureDf.merge(labelDf)
    }
}