package dragon.me.viper2.features.autoclicker

import dragon.me.viper2.utils.MathHelper
import org.apache.commons.math3.stat.descriptive.moment.Skewness
import kotlin.math.pow
import kotlin.math.sqrt

class AutoClickerFeatureExtractor {


    fun extract(samples: List<Long>): AutoClickerFeatures{

        if (samples.size < 2) {

            return AutoClickerFeatures(
                cps = 0.0,
                meanInterval = 0.0,
                intervalStd = 0.0,
                intervalVariance = 0.0,
                maxInterval = 0,
                lag1Autocorrelation = 0.0,
                entropy = 0.0,
                medianInterval = 0.0,
                kurtosisInterval = 0.0,
                skewness = 0.0,
                coefficientOfVariance = 0.0,
                quantizaton_1ms = 0.0,
                quantizaton_2ms = 0.0,
                quantizaton_5ms = 0.0,
            )

        }

        val intervals = samples.zipWithNext()
            .map { (prev, curr) -> curr - prev }

        val mean = intervals.average()

        val variance = intervals.map { interval -> (interval - mean).pow(2) }.average()


        val std = sqrt(variance)
        val  duration = samples.last() - samples.first()

        val cps = if (duration > 0){
            (samples.size - 1) * 1_000.0 / duration
        }else {
            0.0
        }

        return AutoClickerFeatures(
            cps = cps,
            meanInterval = mean,
            intervalStd = std,
            intervalVariance = variance,
            maxInterval = intervals.maxOrNull() ?: 0,
            lag1Autocorrelation = MathHelper().lag1Autocorrelation(intervals.map { it.toDouble() }.toDoubleArray()),
            entropy = MathHelper().entropy(intervals.map { it.toDouble() }.toDoubleArray()),
            medianInterval = MathHelper().median(intervals.map { it.toDouble() }.toDoubleArray()),
            skewness = MathHelper().skewness(intervals.map { it.toDouble() }.toDoubleArray()),
            kurtosisInterval = MathHelper().kurtosis(intervals.map { it.toDouble() }.toDoubleArray()),

            coefficientOfVariance = MathHelper().coefficient(std, mean),
            quantizaton_1ms = MathHelper().quantizationRatio(intervals, 1L),
            quantizaton_2ms = MathHelper().quantizationRatio(intervals, 2L),
            quantizaton_5ms = MathHelper().quantizationRatio(intervals, 5L)
        )

    }
}