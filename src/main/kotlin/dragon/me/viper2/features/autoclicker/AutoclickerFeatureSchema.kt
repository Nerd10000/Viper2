package dragon.me.viper2.features.autoclicker

object AutoClickerFeatureSchema {

    val names = arrayOf(
        "cps",
        "meanInterval",
        "medianInterval",
        "intervalStd",
        "intervalVariance",
        "maxInterval",
        "lag1Autocorrelation",
        "entropy",
        "skewness",
        "kurtosisInterval",
        "coefficientOfVariation"
    )

    val size: Int
        get() = names.size
}