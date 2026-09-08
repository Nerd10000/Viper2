package dragon.me.viper2.ml.internet

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PredictionResponse(
    val model: String,
    val probability: Double,
    val prediction: String,
    @SerialName("model_version")
    val modelVersion: String,
    val contribs: Map<String, Double>
)