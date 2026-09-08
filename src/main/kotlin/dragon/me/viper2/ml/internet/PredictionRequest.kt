package dragon.me.viper2.ml.internet

import dragon.me.viper2.features.autoclicker.AutoClickerFeatures
import kotlinx.serialization.Serializable

@Serializable
data class PredictionRequest(
    val model: String,
    val features: List<Double>
)

