package dragon.me.viper2.ml.autoclicker

import dragon.me.viper2.features.autoclicker.AutoClickerLabel
import dragon.me.viper2.features.autoclicker.AutoClickerTrainingSample
import smile.plot.swing.Canvas
import smile.plot.swing.Legend
import smile.plot.swing.Point
import smile.plot.swing.ScatterPlot
import java.awt.Color
import java.util.Optional
import kotlin.math.sqrt

object AutoClickerPlotter {

    private data class PlotPoint(
        val x: Double,
        val y: Double,
        val sample: AutoClickerTrainingSample
    )

    /**
     * A ScatterPlot that also knows the real sample behind each plotted point,
     * so it can render a tooltip on hover instead of just marking a dot.
     */
    private class TooltipScatterPlot(
        points: Array<Point>,
        legends: Array<Legend>?,
        private val plotPoints: List<PlotPoint>,
        private val tooltipText: (AutoClickerTrainingSample) -> String
    ) : ScatterPlot(points, legends) {

        // Only show a tooltip if the cursor is genuinely close to a point,
        // scaled to the plot's own coordinate range (3% of the diagonal).
        private val hitRadiusSq: Double by lazy {
            val lower = lowerBound
            val upper = upperBound
            val dx = upper[0] - lower[0]
            val dy = upper[1] - lower[1]
            val r = sqrt(dx * dx + dy * dy) * 0.03
            r * r
        }

        override fun tooltip(coord: DoubleArray): Optional<String> {
            var best: PlotPoint? = null
            var bestDistSq = Double.MAX_VALUE

            for (p in plotPoints) {
                val dx = p.x - coord[0]
                val dy = p.y - coord[1]
                val distSq = dx * dx + dy * dy
                if (distSq < bestDistSq) {
                    bestDistSq = distSq
                    best = p
                }
            }

            return if (best != null && bestDistSq <= hitRadiusSq) {
                Optional.of(tooltipText(best.sample))
            } else {
                Optional.empty()
            }
        }
    }

    private fun buildPlot(
        legit: List<PlotPoint>,
        cheat: List<PlotPoint>,
        tooltipText: (AutoClickerTrainingSample) -> String
    ): TooltipScatterPlot {

        val legitGroup = Point(
            legit.map { doubleArrayOf(it.x, it.y) }.toTypedArray(),
            'o',
            Color.GREEN
        )
        val cheatGroup = Point(
            cheat.map { doubleArrayOf(it.x, it.y) }.toTypedArray(),
            'x',
            Color.RED
        )

        val legends = arrayOf(
            Legend("Legit", Color.GREEN),
            Legend("Cheat", Color.RED)
        )

        return TooltipScatterPlot(
            arrayOf(legitGroup, cheatGroup),
            legends,
            legit + cheat,
            tooltipText
        )
    }

    private fun show(plot: TooltipScatterPlot, xLabel: String, yLabel: String, title: String) {
        val figure = plot.figure()
        figure.setAxisLabels(xLabel, yLabel)
        figure.setTitle(title)
        Canvas(figure).window()
    }

    // 1. CPS vs Mean Interval
    fun plotCpsVsMeanInterval(samples: List<AutoClickerTrainingSample>) {
        val legit = samples.filter { it.label == AutoClickerLabel.LEGIT }
            .map { PlotPoint(it.features.cps, it.features.meanInterval, it) }
        val cheat = samples.filter { it.label == AutoClickerLabel.CHEAT }
            .map { PlotPoint(it.features.cps, it.features.meanInterval, it) }

        val plot = buildPlot(legit, cheat) { s ->
            "%s\nCPS: %.2f\nMean Interval: %.1f ms".format(
                s.label, s.features.cps, s.features.meanInterval
            )
        }

        show(plot, "CPS", "Mean Interval (ms)", "CPS vs Mean Interval")
    }

    // 2. CPS vs Interval Std Dev
    fun plotCpsVsIntervalStd(samples: List<AutoClickerTrainingSample>) {
        val legit = samples.filter { it.label == AutoClickerLabel.LEGIT }
            .map { PlotPoint(it.features.cps, it.features.intervalStd, it) }
        val cheat = samples.filter { it.label == AutoClickerLabel.CHEAT }
            .map { PlotPoint(it.features.cps, it.features.intervalStd, it) }

        val plot = buildPlot(legit, cheat) { s ->
            "%s\nCPS: %.2f\nStd Dev: %.1f ms".format(
                s.label, s.features.cps, s.features.intervalStd
            )
        }

        show(plot, "CPS", "Interval Std Dev (ms)", "CPS vs Interval Std Dev")
    }

    // 3. CPS vs Interval Variance
    fun plotCpsVsIntervalVariance(samples: List<AutoClickerTrainingSample>) {
        val legit = samples.filter { it.label == AutoClickerLabel.LEGIT }
            .map { PlotPoint(it.features.cps, it.features.intervalVariance, it) }
        val cheat = samples.filter { it.label == AutoClickerLabel.CHEAT }
            .map { PlotPoint(it.features.cps, it.features.intervalVariance, it) }

        val plot = buildPlot(legit, cheat) { s ->
            "%s\nCPS: %.2f\nVariance: %.1f".format(
                s.label, s.features.cps, s.features.intervalVariance
            )
        }

        show(plot, "CPS", "Interval Variance", "CPS vs Interval Variance")
    }

    // 4. CPS vs Max Interval
    fun plotCpsVsMaxInterval(samples: List<AutoClickerTrainingSample>) {
        val legit = samples.filter { it.label == AutoClickerLabel.LEGIT }
            .map { PlotPoint(it.features.cps, it.features.maxInterval.toDouble(), it) }
        val cheat = samples.filter { it.label == AutoClickerLabel.CHEAT }
            .map { PlotPoint(it.features.cps, it.features.maxInterval.toDouble(), it) }

        val plot = buildPlot(legit, cheat) { s ->
            "%s\nCPS: %.2f\nMax Interval: %d ms".format(
                s.label, s.features.cps, s.features.maxInterval
            )
        }

        show(plot, "CPS", "Max Interval (ms)", "CPS vs Max Interval")
    }

    // 5. CPS vs Lag1 Autocorrelation
    fun plotCpsVsLag1Autocorrelation(samples: List<AutoClickerTrainingSample>) {
        val legit = samples.filter { it.label == AutoClickerLabel.LEGIT }
            .map { PlotPoint(it.features.cps, it.features.lag1Autocorrelation, it) }
        val cheat = samples.filter { it.label == AutoClickerLabel.CHEAT }
            .map { PlotPoint(it.features.cps, it.features.lag1Autocorrelation, it) }

        val plot = buildPlot(legit, cheat) { s ->
            "%s\nCPS: %.2f\nLag1 Autocorrelation: %.3f".format(
                s.label, s.features.cps, s.features.lag1Autocorrelation
            )
        }

        show(plot, "CPS", "Lag1 Autocorrelation", "CPS vs Lag1 Autocorrelation")
    }

    // 6. CPS vs Entropy (Top feature in model evaluation)
    fun plotCpsVsEntropy(samples: List<AutoClickerTrainingSample>) {
        val legit = samples.filter { it.label == AutoClickerLabel.LEGIT }
            .map { PlotPoint(it.features.cps, it.features.entropy, it) }
        val cheat = samples.filter { it.label == AutoClickerLabel.CHEAT }
            .map { PlotPoint(it.features.cps, it.features.entropy, it) }

        val plot = buildPlot(legit, cheat) { s ->
            "%s\nCPS: %.2f\nEntropy: %.3f".format(
                s.label, s.features.cps, s.features.entropy
            )
        }

        show(plot, "CPS", "Entropy", "CPS vs Entropy")
    }

    // 7. Mean Interval vs Std Dev
    fun plotMeanIntervalVsStd(samples: List<AutoClickerTrainingSample>) {
        val legit = samples.filter { it.label == AutoClickerLabel.LEGIT }
            .map { PlotPoint(it.features.meanInterval, it.features.intervalStd, it) }
        val cheat = samples.filter { it.label == AutoClickerLabel.CHEAT }
            .map { PlotPoint(it.features.meanInterval, it.features.intervalStd, it) }

        println("Legit points: ${legit.size}")
        println("Cheat points: ${cheat.size}")

        val plot = buildPlot(legit, cheat) { s ->
            "%s\nMean Interval: %.1f ms\nStd Dev: %.1f ms\nCPS: %.2f".format(
                s.label, s.features.meanInterval, s.features.intervalStd, s.features.cps
            )
        }

        show(plot, "Mean Interval (ms)", "Interval Std Dev (ms)", "Mean Interval vs Std Dev")
    }

    /**
     * Renders feature comparison windows for all metrics vs CPS.
     */
    fun plotAll(samples: List<AutoClickerTrainingSample>) {
        plotCpsVsEntropy(samples)
        plotCpsVsIntervalStd(samples)
        plotCpsVsIntervalVariance(samples)
        plotCpsVsMeanInterval(samples)
        plotCpsVsMaxInterval(samples)
        plotCpsVsLag1Autocorrelation(samples)
        plotMeanIntervalVsStd(samples)
    }
}