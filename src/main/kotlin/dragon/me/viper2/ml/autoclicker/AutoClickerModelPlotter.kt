package dragon.me.viper2.ml.autoclicker

import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Font
import java.awt.GridLayout
import javax.swing.BorderFactory
import javax.swing.JComponent
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import smile.classification.RandomForest
import smile.data.DataFrame
import smile.plot.swing.BarPlot
import smile.plot.swing.Canvas
import smile.plot.swing.LinePlot
import smile.plot.swing.Point

object AutoClickerModelPlotter {

    /**
     * Renders a native Swing Grid Confusion Matrix with raw counts and percentages,
     * replacing Smile's buggy Heatmap component.
     */
    private fun createConfusionMatrixPanel(actual: IntArray, predicted: IntArray): JPanel {
        var tn = 0; var fp = 0; var fn = 0; var tp = 0

        actual.zip(predicted).forEach { (act, pred) ->
            when {
                act == 0 && pred == 0 -> tn++
                act == 0 && pred == 1 -> fp++
                act == 1 && pred == 0 -> fn++
                else -> tp++
            }
        }

        val total = (tn + fp + fn + tp).toDouble().coerceAtLeast(1.0)

        fun createCell(count: Int, label: String, isCorrect: Boolean): JPanel {
            val pct = (count / total * 100)
            val bgColor = if (isCorrect) Color(230, 245, 233) else Color(253, 237, 237)
            val textColor = if (isCorrect) Color(39, 110, 57) else Color(176, 42, 42)

            return JPanel(GridLayout(2, 1)).apply {
                background = bgColor
                border = BorderFactory.createLineBorder(Color(210, 215, 220), 1)

                val countLabel = JLabel("$count", SwingConstants.CENTER).apply {
                    font = Font("Segoe UI", Font.BOLD, 22)
                    foreground = textColor
                }
                val subLabel = JLabel("$label (%.1f%%)".format(pct), SwingConstants.CENTER).apply {
                    font = Font("Segoe UI", Font.PLAIN, 12)
                    foreground = textColor
                }

                add(countLabel)
                add(subLabel)
            }
        }

        return JPanel(GridLayout(3, 3, 4, 4)).apply {
            background = Color.WHITE
            border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

            // Row 1: Header
            add(JLabel("")) // Empty top-left cell
            add(JLabel("Pred Legit", SwingConstants.CENTER).apply { font = Font("Segoe UI", Font.BOLD, 12) })
            add(JLabel("Pred Cheat", SwingConstants.CENTER).apply { font = Font("Segoe UI", Font.BOLD, 12) })

            // Row 2: Actual Legit
            add(JLabel("Actual Legit", SwingConstants.RIGHT).apply { font = Font("Segoe UI", Font.BOLD, 12) })
            add(createCell(tn, "TN", true))
            add(createCell(fp, "FP", false))

            // Row 3: Actual Cheat
            add(JLabel("Actual Cheat", SwingConstants.RIGHT).apply { font = Font("Segoe UI", Font.BOLD, 12) })
            add(createCell(fn, "FN", false))
            add(createCell(tp, "TP", true))
        }
    }

    private fun createRocCanvas(actual: IntArray, probabilities: DoubleArray): Canvas {
        val order = probabilities.indices.sortedByDescending { probabilities[it] }
        val totalPos = actual.count { it == 1 }.toDouble().coerceAtLeast(1.0)
        val totalNeg = (actual.size - totalPos).coerceAtLeast(1.0)

        var tp = 0
        var fp = 0
        val rocPoints = ArrayList<DoubleArray>(actual.size + 2).apply {
            add(doubleArrayOf(0.0, 0.0))
            for (i in order) {
                if (actual[i] == 1) tp++ else fp++
                add(doubleArrayOf(fp / totalNeg, tp / totalPos))
            }
        }

        val auc = rocPoints.zipWithNext().sumOf { (prev, curr) ->
            (curr[0] - prev[0]) * (prev[1] + curr[1]) / 2.0
        }

        val pointsArray = rocPoints.toTypedArray()

        // Combine line and scatter points for a clean ROC line
        val linePlot = LinePlot.of(pointsArray, Color(41, 128, 185))
        val figure = linePlot.figure().apply {
            add(Point(pointsArray, '.', Color(41, 128, 185)))
            setAxisLabels("False Positive Rate", "True Positive Rate")
            setTitle("ROC Curve (AUC = %.3f)".format(auc))
        }

        return Canvas(figure)
    }

    private fun createFeatureImportanceCanvas(model: RandomForest, featureNames: Array<String>): Canvas {
        val importance = model.importance()

        val sortedPairs = featureNames.zip(importance.toTypedArray())
            .sortedByDescending { it.second }

        val names = sortedPairs.map { it.first }.toTypedArray()

        // Create an N x 1 matrix (N data groups, 1 bar each)
        val data = Array(sortedPairs.size) { i ->
            doubleArrayOf(sortedPairs[i].second)
        }

        // Pass the N x 1 data matrix along with the N labels
        val barPlot = BarPlot.of(data, names)

        val figure = barPlot.figure().apply {
            setTitle("Feature Importance")
            setAxisLabels("Feature", "Importance")

        }

        return Canvas(figure)
    }

    private fun createCard(
        title: String,
        component: JComponent,
        width: Int = 500,
        height: Int = 400
    ): JPanel {
        return JPanel(BorderLayout()).apply {
            background = Color(245, 247, 250)
            border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color(220, 224, 230), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            )

            val header = JLabel(title, SwingConstants.CENTER).apply {
                font = Font("Segoe UI", Font.BOLD, 15)
                foreground = Color(44, 62, 80)
                border = BorderFactory.createEmptyBorder(0, 0, 8, 0)
            }


            component.preferredSize = Dimension(width, height)
            component.font = Font("Segoe UI", Font.PLAIN, 10)
            add(header, BorderLayout.NORTH)
            add(component, BorderLayout.CENTER)
        }
    }

    fun plotModelEvaluation(
        model: RandomForest,
        testOf: DataFrame,
        actual: IntArray,
        predicted: IntArray,
        featureNames: Array<String>
    ) {
        val posteriori = DoubleArray(2)
        val probabilities = DoubleArray(testOf.nrow()) { i ->
            model.predict(testOf.get(i), posteriori)
            posteriori[1]
        }

        SwingUtilities.invokeLater {
            val frame = JFrame("Model Evaluation Dashboard").apply {
                defaultCloseOperation = JFrame.DISPOSE_ON_CLOSE
                contentPane.background = Color(236, 240, 241)
            }

            val mainPanel = JPanel(GridLayout(1, 3, 15, 0)).apply {
                background = Color(236, 240, 241)
                border = BorderFactory.createEmptyBorder(15, 15, 15, 15)

                add(createCard("Confusion Matrix", createConfusionMatrixPanel(actual, predicted), width = 300))
                add(createCard("ROC Curve", createRocCanvas(actual, probabilities), width = 500))
                add(createCard("Feature Importance", createFeatureImportanceCanvas(model, featureNames),width = 750))
            }

            frame.add(mainPanel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }
    }
}