package dragon.me.viper2.features.autoclicker.supervised

import dragon.me.viper2.features.autoclicker.AutoClickerFeatures

data class AutoClickerTrainingSample(
    val features: AutoClickerFeatures,
    val label: AutoClickerLabel,
)

enum class AutoClickerLabel {
    LEGIT,
    CHEAT
}
