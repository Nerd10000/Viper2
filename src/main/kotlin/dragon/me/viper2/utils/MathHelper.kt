package dragon.me.viper2.utils

import org.apache.commons.math3.stat.descriptive.moment.Kurtosis
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

class MathHelper {

    fun angleDelta(current: Float, previous: Float): Float {
        var delta = current - previous

        if (delta > 180f) {
            delta -= 360f
        } else if (delta < -180f) {
            delta += 360f
        }

        return delta
    }
    fun lag1Autocorrelation(intervals: DoubleArray): Double {

        if (intervals.size < 3) return 0.0

        val mean = intervals.average()
        var num = 0.0
        var den = 0.0

        for (i in 0 until intervals.size - 1) {
            num += (intervals[i] - mean) * (intervals[i + 1] - mean)
        }

        for (i in intervals.indices) {

            den += (intervals[i] - mean).pow(2.0)
        }

        return if (den == 0.0) 0.0 else num / den

    }

    fun entropy(intervals: DoubleArray, binSizeMs: Double = 10.0): Double {
        if (intervals.isEmpty()) return 0.0

        val counts = intervals
            .map { (it / binSizeMs).toInt() }
            .groupingBy { it }
            .eachCount()

        val total = intervals.size.toDouble()
        var entropy = 0.0

        for ((_, count) in counts) {
            val p = count / total
            if (p > 0) {
                entropy -= p * (ln(p) / ln(2.0))
            }
        }
        return entropy
    }

    fun median(intervals: DoubleArray): Double {

        if (intervals.isEmpty()) return 0.0

        val sorted = intervals.sorted()
        val middle: Int = sorted.size / 2

        if (sorted.size % 2 == 0) {

            return sorted[middle] + sorted[middle -1]
        }else {
            return sorted[middle]
        }

    }

    fun skewness(intervals: DoubleArray, isSample: Boolean = true): Double {

        if (intervals.isEmpty()) {
            println("Error: Dataset is empty.")
            return 0.0
        }
        if (isSample && intervals.size < 3) {
            println("Error: Sample skewness requires at least 3 data points.")
            return 0.0
        }
        if (!isSample && intervals.size < 2) {
            println("Error: Population skewness requires at least 2 data points.")
            return 0.0
        }

        val n = intervals.size.toDouble()
        val mean =intervals.average()

        // Calculate standard deviation
        val variance = intervals.sumOf { (it - mean).pow(2) } / if (isSample) (n - 1) else n
        val stdDev = sqrt(variance)
        if (stdDev == 0.0) {
            println("Error: Standard deviation is zero, skewness undefined.")
            return 0.0
        }

        // Calculate skewness
        val m3 = intervals.sumOf { (it - mean).pow(3) } / if (isSample) (n - 1) else n
        val skewness = m3 / stdDev.pow(3)

        // Adjust for sample skewness bias
        return if (isSample) {
            (sqrt(n * (n - 1)) / (n - 2)) * skewness
        } else {
            skewness
        }

    }
    fun kurtosis(intervals: DoubleArray): Double {

        val kurtosis = Kurtosis()

        return kurtosis.evaluate(intervals)

    }

    fun coefficient(std: Double, mean: Double): Double {

        return std / mean


    }

    fun quantizationRatio(
        intervals: List<Long>,
        bucketSize: Long = 2L,
        minimumBucketCount: Int = 3
    ): Double {
        if (intervals.size < minimumBucketCount) return 0.0

        val buckets = intervals
            .map { (it.toDouble() / bucketSize).roundToInt().toLong() }
            .groupingBy { it }
            .eachCount()

        val clustered = buckets.values
            .filter { it >= minimumBucketCount }
            .sum()

        return clustered.toDouble() / intervals.size
    }

    fun euclideanDistance(
        a: DoubleArray,
        b: DoubleArray
    ): Double {
        require(a.size == b.size)

        var sum = 0.0

        for (i in a.indices) {
            val difference = a[i] - b[i]
            sum += difference * difference
        }

        return kotlin.math.sqrt(sum)
    }
}