package dragon.me.viper2.ml

import dragon.me.viper2.features.autoclicker.AutoClickerFeatureExtractor
import dragon.me.viper2.features.autoclicker.AutoClickerLabel
import dragon.me.viper2.features.autoclicker.AutoClickerTrainingSample
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import java.io.File
import java.io.FileReader
import java.nio.file.Files
import java.nio.file.Path

class AutoClickerDatasetLoader {

    private val extractor: AutoClickerFeatureExtractor = AutoClickerFeatureExtractor()

    fun load(root: Path) : List<AutoClickerTrainingSample>{

        // 1. Legit 2. Cheat

        val samples = mutableListOf<AutoClickerTrainingSample>()

        samples += loadFolder(root.resolve("legit"),
            AutoClickerLabel.LEGIT)

        samples += loadFolder(root.resolve("cheat"),
            AutoClickerLabel.CHEAT)

        return samples
    }

    private fun loadFolder(folder: Path, label: AutoClickerLabel) : List<AutoClickerTrainingSample> {

        if (!Files.exists(folder)) return emptyList()

        val result = mutableListOf<AutoClickerTrainingSample>()


        Files.list(folder).use { s ->

            s.filter { it.toString().endsWith(".csv") }
                .forEach { file ->

                    val timestamps = readCsv(file)
                    val windows = splitIntoWindows(timestamps)

                    for (window in windows) {

                        val features = extractor.extract(window)

                        result += AutoClickerTrainingSample(
                            features = features,
                            label = label
                        )
                    }
                 }
        }
        return result

    }

    private fun readCsv(file: Path): List<Long> {

        FileReader(file.toFile()).use { reader ->
            CSVParser(reader, CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .build()).use { csvParser -> return csvParser.records.map { it.get("timestamp").toLong() }}
        }

    }
    private fun splitIntoWindows(
        timestamps: List<Long>,
        window: Long = 5_000
    ) : List<List<Long>> {

        if (timestamps.isEmpty()) return emptyList()

        val windows = mutableListOf<List<Long>>()

        var start = timestamps.first()

        var current = mutableListOf<Long>()

        for (time in timestamps){

            if (time - start >= window){

                if (current.size >= 10){
                    windows.add(current)
                }
                current = mutableListOf()
                start = time

            }
            current.add(time)   // fixed: push the actual timestamp, not the window size

        }
        if (current.size >= 10){
            windows.add(current)
        }
        return windows
    }

}