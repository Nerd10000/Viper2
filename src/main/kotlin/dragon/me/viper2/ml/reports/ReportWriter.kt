package dragon.me.viper2.ml.reports

import java.nio.file.Path

interface ReportWriter {

    fun write( report: TrainingReport, directory: Path)
}