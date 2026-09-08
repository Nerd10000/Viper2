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
    val skewness: Double,

    val coefficientOfVariance: Double,
    val quantizaton_1ms: Double,
    val quantizaton_2ms: Double,
    val quantizaton_5ms: Double,
){

    fun toArray(): DoubleArray = doubleArrayOf(
        cps,
        meanInterval,
        intervalStd,
        intervalVariance,
        maxInterval.toDouble(),
        lag1Autocorrelation,
        entropy,
        medianInterval,
        skewness,
        kurtosisInterval,
        coefficientOfVariance,
        quantizaton_1ms,
        quantizaton_2ms,
        quantizaton_5ms,
    )

    companion object{

        fun dimensions(): Int{

            return 14

        }

    }
}