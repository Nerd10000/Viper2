package dragon.me.viper2.ml.reports

import java.nio.file.Files
import java.nio.file.Path
import kotlin.math.abs
import kotlin.math.max

// --- Additional Data Structures ---

data class Point(val x: Double, val y: Double)

data class FeatureCorrelation(
    val feature1: String,
    val feature2: String,
    val value: Double
)

class HtmlReportWriter : ReportWriter {

    override fun write(report: TrainingReport, directory: Path) {
        Files.createDirectories(directory)

        val html = buildHtml(report)

        Files.writeString(
            directory.resolve("${report.modelName}-${report.modelVersion}-report.html"),
            html
        )
    }

    fun buildHtml(report: TrainingReport): String {
        val template = javaClass.getResourceAsStream("/report-template.html")
            ?.bufferedReader()
            ?.use { it.readText() }
            ?: error("Could not find 'report-template.html' in resources!")

        return template
            .replace("{{NAME}}", report.modelName)
            .replace("{{VERSION}}", report.modelVersion)
            .replace("{{TOTAL_SAMPLES}}", report.dataset.totalSamples.toString())
            .replace("{{ACCURACY}}", formatPercent(report.metrics.accuracy))
            .replace("{{PRECISION}}", formatPercent(report.metrics.precision))
            .replace("{{RECALL}}", formatPercent(report.metrics.recall))
            .replace("{{F1}}", formatPercent(report.metrics.f1))
            .replace("{{FEATURE_IMPORTANCE}}", renderFeatureImportance(report.features))
            .replace("{{CONFUSION_MATRIX}}", renderConfusionMatrix(report.metrics.confusionMatrix))

            // Ensure these two reference report fields directly:
            .replace("{{PREDICTION_CONFIDENCE_DISTRIBUTION}}", renderPredictionConfidence(report.predictionDistribution))
            .replace("{{FEATURE_DISTRIBUTION}}", renderFeatureDistribution(report.featureDistributions))

            .replace("{{ROC_CURVE}}", renderRocCurve(report.metrics.rocPoints))
            .replace("{{PRECISION_RECALL_CURVE}}", renderPrecisionRecallCurve(report.metrics.prPoints))
            .replace("{{TRAIN_TEST_DISTRIBUTION}}", renderDatasetDistribution(report.dataset))
            .replace(
                "{{FEATURE_CORRELATION_MATRIX}}",
                renderCorrelationMatrix(report.features.map { it.name }, report.correlations)
            )
    }

    // --- Graph 1: Feature Importance ---
    private fun renderFeatureImportance(features: List<FeatureImportance>): String {
        if (features.isEmpty()) return "<p>No feature importance data available.</p>"

        val total = features.sumOf { it.importance }
        val width = 700
        val rowHeight = 42
        val chartHeight = features.size * rowHeight + 30
        val labelWidth = 190
        val chartWidth = 400
        val maxImportance = features.maxOf { it.importance }

        val bars = features.mapIndexed { index, feature ->
            val y = index * rowHeight + 15
            val percentage = if (total > 0) feature.importance / total * 100 else 0.0
            val barWidth = if (maxImportance > 0) (feature.importance / maxImportance) * chartWidth else 0.0

            """
            <text x="0" y="${y + 20}" class="chart-label">${escapeHtml(feature.name)}</text>
            <rect x="$labelWidth" y="$y" width="$barWidth" height="24" rx="5" class="feature-bar"></rect>
            <text x="${labelWidth + barWidth + 10}" y="${y + 18}" class="chart-value">${"%.2f".format(percentage)}%</text>
            """.trimIndent()
        }.joinToString("\n")

        val rows = features.joinToString("\n") { feature ->
            val percentage = if (total > 0) feature.importance / total * 100 else 0.0
            """
            <tr>
                <td>${escapeHtml(feature.name)}</td>
                <td>${"%.2f".format(percentage)}%</td>
            </tr>
            """.trimIndent()
        }

        return """
        <div class="feature-importance-container">
            <div class="feature-chart">
                <svg viewBox="0 0 $width $chartHeight" xmlns="http://www.w3.org/2000/svg">
                    $bars
                </svg>
            </div>
            <div class="feature-table">
                <table>
                    <thead>
                        <tr>
                            <th>Feature</th>
                            <th>Importance</th>
                        </tr>
                    </thead>
                    <tbody>
                        $rows
                    </tbody>
                </table>
            </div>
        </div>
        """.trimIndent()
    }

    // --- Graph 2: Confusion Matrix ---
    private fun renderConfusionMatrix(matrix: ConfusionMatrix?): String {
        if (matrix == null) return "<p>No confusion matrix data available.</p>"

        return """
        <div class="confusion-matrix-wrapper">
            <table class="confusion-matrix">
                <thead>
                    <tr>
                        <th colspan="2" rowspan="2"></th>
                        <th colspan="2">Predicted</th>
                    </tr>
                    <tr>
                        <th>Legit</th>
                        <th>Cheat</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <th rowspan="2">Actual</th>
                        <th>Legit</th>
                        <td class="cell-tn">TN: ${matrix.trueNegative}</td>
                        <td class="cell-fp">FP: ${matrix.falsePositive}</td>
                    </tr>
                    <tr>
                        <th>Cheat</th>
                        <td class="cell-fn">FN: ${matrix.falseNegative}</td>
                        <td class="cell-tp">TP: ${matrix.truePositive}</td>
                    </tr>
                </tbody>
            </table>
        </div>
        """.trimIndent()
    }

    // --- Graph 3: Feature Distribution ---
    private fun renderFeatureDistribution(distributions: List<FeatureDistribution>): String {
        if (distributions.isEmpty()) return "<p>No feature distribution data available.</p>"

        val charts = distributions.joinToString("\n") { dist ->
            val binCount = 10
            val allValues = dist.legit + dist.cheat
            if (allValues.isEmpty()) return@joinToString ""

            val minVal = allValues.minOrNull() ?: 0.0
            val maxVal = allValues.maxOrNull() ?: 1.0
            val step = if (maxVal == minVal) 1.0 else (maxVal - minVal) / binCount

            val legitBins = IntArray(binCount)
            val cheatBins = IntArray(binCount)

            dist.legit.forEach { v ->
                val idx = ((v - minVal) / step).toInt().coerceIn(0, binCount - 1)
                legitBins[idx]++
            }
            dist.cheat.forEach { v ->
                val idx = ((v - minVal) / step).toInt().coerceIn(0, binCount - 1)
                cheatBins[idx]++
            }

            val maxFreq = max(legitBins.maxOrNull() ?: 1, cheatBins.maxOrNull() ?: 1).toDouble()

            val bars = (0 until binCount).joinToString("\n") { i ->
                val x = i * 28 + 35
                val legitH = (legitBins[i] / maxFreq) * 100
                val cheatH = (cheatBins[i] / maxFreq) * 100
                val legitY = 130 - legitH
                val cheatY = 130 - cheatH

                """
                <rect x="$x" y="$legitY" width="10" height="$legitH" fill="#2ecc71" opacity="0.7">
                    <title>Legit: ${legitBins[i]}</title>
                </rect>
                <rect x="${x + 11}" y="$cheatY" width="10" height="$cheatH" fill="#e74c3c" opacity="0.7">
                    <title>Cheat: ${cheatBins[i]}</title>
                </rect>
                """.trimIndent()
            }

            """
            <div class="dist-card" style="display:inline-block; margin: 10px;">
                <h4>${escapeHtml(dist.name)}</h4>
                <svg viewBox="0 0 320 160" width="320" height="160" xmlns="http://www.w3.org/2000/svg">
                    <line x1="30" y1="130" x2="310" y2="130" stroke="#ccc"/>
                    <line x1="30" y1="10" x2="30" y2="130" stroke="#ccc"/>
                    $bars
                </svg>
            </div>
            """.trimIndent()
        }

        return "<div class=\"feature-distributions-grid\">$charts</div>"
    }

    // --- Graph 4: Prediction Confidence Distribution ---
    private fun renderPredictionConfidence(pred: PredictionDistribution?): String {
        if (pred == null || (pred.legit.isEmpty() && pred.cheat.isEmpty())) {
            return "<p>No prediction confidence distribution available.</p>"
        }

        val binCount = 10
        val legitBins = IntArray(binCount)
        val cheatBins = IntArray(binCount)

        pred.legit.forEach { score ->
            val idx = (score * binCount).toInt().coerceIn(0, binCount - 1)
            legitBins[idx]++
        }
        pred.cheat.forEach { score ->
            val idx = (score * binCount).toInt().coerceIn(0, binCount - 1)
            cheatBins[idx]++
        }

        val maxFreq = max(legitBins.maxOrNull() ?: 1, cheatBins.maxOrNull() ?: 1).toDouble()

        val bars = (0 until binCount).joinToString("\n") { i ->
            val x = i * 42 + 45
            val legitH = (legitBins[i] / maxFreq) * 140
            val cheatH = (cheatBins[i] / maxFreq) * 140
            val legitY = 160 - legitH
            val cheatY = 160 - cheatH

            val label = "%.1f".format(i * 0.1)

            """
            <rect x="$x" y="$legitY" width="16" height="$legitH" fill="#2ecc71" opacity="0.7">
                <title>Legit: ${legitBins[i]}</title>
            </rect>
            <rect x="${x + 18}" y="$cheatY" width="16" height="$cheatH" fill="#e74c3c" opacity="0.7">
                <title>Cheat: ${cheatBins[i]}</title>
            </rect>
            <text x="${x + 17}" y="175" font-size="10" text-anchor="middle">$label</text>
            """.trimIndent()
        }

        return """
        <div class="chart-container">
            <svg viewBox="0 0 500 200" xmlns="http://www.w3.org/2000/svg">
                <line x1="40" y1="160" x2="480" y2="160" stroke="#ccc"/>
                <line x1="40" y1="20" x2="40" y2="160" stroke="#ccc"/>
                $bars
                <text x="260" y="195" font-size="11" text-anchor="middle">Confidence Score</text>
            </svg>
        </div>
        """.trimIndent()
    }

    // --- Graph 5: ROC Curve ---
    private fun renderRocCurve(points: List<Point>): String {
        if (points.isEmpty()) return "<p>No ROC curve data available.</p>"

        val pathData = points.joinToString(" L ") { p ->
            val x = 40 + (p.x * 240)
            val y = 260 - (p.y * 240)
            "$x,$y"
        }

        return """
        <div class="chart-container">
            <svg viewBox="0 0 300 300" xmlns="http://www.w3.org/2000/svg">
                <line x1="40" y1="260" x2="280" y2="260" stroke="#333" stroke-width="2"/>
                <line x1="40" y1="20" x2="40" y2="260" stroke="#333" stroke-width="2"/>
                <line x1="40" y1="260" x2="280" y2="20" stroke="#aaa" stroke-dasharray="4"/>
                <path d="M $pathData" fill="none" stroke="#e74c3c" stroke-width="3"/>
                <text x="160" y="295" text-anchor="middle" font-size="12">False Positive Rate</text>
                <text x="15" y="140" font-size="12" transform="rotate(-90, 15, 140)" text-anchor="middle">True Positive Rate</text>
            </svg>
        </div>
        """.trimIndent()
    }

    // --- Graph 6: Precision–Recall Curve ---
    private fun renderPrecisionRecallCurve(points: List<Point>): String {
        if (points.isEmpty()) return "<p>No Precision-Recall curve data available.</p>"

        val pathData = points.joinToString(" L ") { p ->
            val x = 40 + (p.x * 240)
            val y = 260 - (p.y * 240)
            "$x,$y"
        }

        return """
        <div class="chart-container">
            <svg viewBox="0 0 300 300" xmlns="http://www.w3.org/2000/svg">
                <line x1="40" y1="260" x2="280" y2="260" stroke="#333" stroke-width="2"/>
                <line x1="40" y1="20" x2="40" y2="260" stroke="#333" stroke-width="2"/>
                <path d="M $pathData" fill="none" stroke="#2ecc71" stroke-width="3"/>
                <text x="160" y="295" text-anchor="middle" font-size="12">Recall</text>
                <text x="15" y="140" font-size="12" transform="rotate(-90, 15, 140)" text-anchor="middle">Precision</text>
            </svg>
        </div>
        """.trimIndent()
    }

    // --- Graph 7: Training/Test Dataset Distribution ---
    private fun renderDatasetDistribution(dataset: DatasetInfo, trainRatio: Double = 0.8): String {
        val total = dataset.totalSamples
        if (total == 0) return "<p>No dataset distribution data available.</p>"

        val trainCount = (total * trainRatio).toInt()
        val testCount = total - trainCount

        val trainPct = trainRatio * 100
        val testPct = (1.0 - trainRatio) * 100

        val legitPct = (dataset.legitSamples.toDouble() / total) * 100
        val cheatPct = (dataset.cheatSamples.toDouble() / total) * 100

        return """
        <div class="dataset-split-container" style="max-width: 600px;">
            <h4>Train / Test Split</h4>
            <div style="display: flex; height: 26px; border-radius: 4px; overflow: hidden; margin-bottom: 15px;">
                <div style="width: ${trainPct}%; background-color: #3498db; color: white; text-align: center; line-height: 26px; font-size: 12px;">
                    Train: ${"%.1f".format(trainPct)}% ($trainCount)
                </div>
                <div style="width: ${testPct}%; background-color: #e67e22; color: white; text-align: center; line-height: 26px; font-size: 12px;">
                    Test: ${"%.1f".format(testPct)}% ($testCount)
                </div>
            </div>

            <h4>Class Balance (Legit vs. Cheat)</h4>
            <div style="display: flex; height: 26px; border-radius: 4px; overflow: hidden;">
                <div style="width: ${legitPct}%; background-color: #2ecc71; color: white; text-align: center; line-height: 26px; font-size: 12px;">
                    Legit: ${"%.1f".format(legitPct)}% (${dataset.legitSamples})
                </div>
                <div style="width: ${cheatPct}%; background-color: #e74c3c; color: white; text-align: center; line-height: 26px; font-size: 12px;">
                    Cheat: ${"%.1f".format(cheatPct)}% (${dataset.cheatSamples})
                </div>
            </div>
        </div>
        """.trimIndent()
    }

    // --- Graph 8: Feature Correlation Matrix ---
    private fun renderCorrelationMatrix(featureNames: List<String>, correlations: List<FeatureCorrelation>): String {
        if (featureNames.isEmpty()) return "<p>No correlation matrix data available.</p>"

        val corrMap = correlations.associateBy { Pair(it.feature1, it.feature2) }

        val headerCols = featureNames.joinToString("") { "<th>${escapeHtml(it)}</th>" }

        val bodyRows = featureNames.joinToString("\n") { f1 ->
            val cols = featureNames.joinToString("") { f2 ->
                val score = when {
                    f1 == f2 -> 1.0
                    else -> corrMap[Pair(f1, f2)]?.value ?: corrMap[Pair(f2, f1)]?.value ?: 0.0
                }

                val color = if (score >= 0) {
                    "rgba(52, 152, 219, ${"%.2f".format(score)})"
                } else {
                    "rgba(231, 76, 60, ${"%.2f".format(abs(score))})"
                }

                """<td style="background-color: $color; text-align: center; font-size: 11px;">${"%.2f".format(score)}</td>"""
            }
            "<tr><th>${escapeHtml(f1)}</th>$cols</tr>"
        }

        return """
        <div class="correlation-matrix-wrapper" style="overflow-x: auto;">
            <table class="correlation-table">
                <thead>
                    <tr><th></th>$headerCols</tr>
                </thead>
                <tbody>
                    $bodyRows
                </tbody>
            </table>
        </div>
        """.trimIndent()
    }

    private fun escapeHtml(value: String): String {
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }

    private fun formatPercent(value: Double?): String {
        return value?.let {
            "%.2f%%".format(it * 100)
        } ?: "N/A"
    }
}