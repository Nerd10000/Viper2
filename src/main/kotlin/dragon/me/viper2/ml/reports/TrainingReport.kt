package dragon.me.viper2.ml.reports

import kotlin.time.Duration
import kotlin.time.Instant

data class TrainingReport(

    val modelName: String,
    val modelVersion: String,
    val algorithm: String,

    val start: Instant,
    val end: Instant,
    val duration: Duration,

    val dataset : DatasetInfo,
    val metrics : TrainingMetrics,

    val features: List<FeatureImportance>,

    val featureDistributions: List<FeatureDistribution> = emptyList(),
    val predictionDistribution: PredictionDistribution? = null,

    val correlations: List<FeatureCorrelation> = emptyList()
)

data class DatasetInfo(

    val totalSamples: Int,
    val legitSamples: Int,
    val cheatSamples: Int,
    val featureCount: Int

)

data class TrainingMetrics(

    val accuracy: Double? = null,
    val precision: Double? = null,
    val recall: Double? = null,

    val f1 : Double? = null,
    val rocAuc : Double? = null,

    val confusionMatrix: ConfusionMatrix? = null,
    val rocPoints: List<Point> = emptyList(),
    val prPoints: List<Point> = emptyList()

)

data class FeatureImportance(

    val name: String,
    val importance: Double,

)

data class ConfusionMatrix(

    val trueNegative: Int,
    val truePositive: Int,
    val falseNegative: Int,
    val falsePositive: Int,

)

data class FeatureDistribution(
    val name: String,
    val legit: List<Double>,
    val cheat: List<Double>,
)

data class PredictionDistribution(

    val legit : List<Double>,
    val cheat : List<Double>,

)