package dragon.me.viper2.features.autoclicker

data class AutoClickerFeatures(

    val cps: Double,
    val meanInterval: Double,
    val intervalStd: Double,
    val intervalVariance: Double,

    val maxInterval: Long,
    val lag1Autocorrelation: Double,
    val entropy: Double,

    val medianInterval: Double,
    val kurtosisInterval : Double,
    val skewness: Double
)