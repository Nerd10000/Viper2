package dragon.me.viper2.features.autoclicker

data class AutoClickerTrainingSample(
    val features: AutoClickerFeatures,
    val label: AutoClickerLabel,
)

enum class AutoClickerLabel {
    LEGIT,
    CHEAT
}
