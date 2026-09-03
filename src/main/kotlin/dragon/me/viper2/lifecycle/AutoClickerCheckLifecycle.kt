package dragon.me.viper2.lifecycle

import dragon.me.viper2.Viper2
import dragon.me.viper2.features.autoclicker.AutoClickerFeatureExtractor
import dragon.me.viper2.features.autoclicker.AutoClickerFeatures
import dragon.me.viper2.features.autoclicker.AutoClickerLabel
import dragon.me.viper2.features.autoclicker.AutoClickerTrainingSample
import dragon.me.viper2.ml.autoclicker.AutoClickerMlBootstrapper
import dragon.me.viper2.repos.PlayerDataRepo
import org.bukkit.Bukkit
import smile.data.DataFrame
import smile.data.Tuple
import kotlin.time.Clock

object AutoClickerCheckLifecycle  {

    fun lifecycle(repo: PlayerDataRepo) {

        val task = Bukkit.getScheduler().runTaskTimerAsynchronously(Viper2.plugin, Runnable {
            //Viper2.plugin.logger.info { "Hello from check lifecycle!" }
            for ((uuid, data) in repo.repository) {

                if (data.clickTracker.timestamps().isEmpty()) continue

                if ((System.currentTimeMillis() - data.clickTracker.timestamps().first()) >= 5_000L) {

                    val feature = AutoClickerFeatureExtractor()
                        .extract(data.clickTracker.timestamps())

                    val tuple = DataFrame.of(arrayOf(feature.toArray()),
                        "cps",
                        "meanInterval",
                        "intervalStd",
                        "intervalVariance",
                        "maxInterval",
                        "lag1Autocorrelation",
                        "entropy",
                        "medianInterval",
                        "skewness",
                        "kurtosisInterval")

                    val probs = DoubleArray(2)

                    val result = AutoClickerMlBootstrapper.model.predict(tuple.get(0), probs)
                    val confidence = probs[result] * 100

//

                    val buffer = when {
                        confidence >= 90.0 -> 2.0
                        confidence <= 75.0 -> 1.5
                        confidence <= 60.0 -> 1.0
                        else -> 0.0
                    }
                    Viper2.plugin.logger.info {
                        "Result: $result | confidence: ${"%.1f".format(confidence)}% | probs=${probs.contentToString()} | buffer: ${"%.1f".format(data.bufferTracker.getTracker("AutoclickerML"))} | buffer-delta=${buffer}"
                    }
                    if (result == 1) {

                        data.bufferTracker.register("AutoclickerML", data.bufferTracker.getTracker("AutoclickerML") + buffer as Double)

                        if (data.bufferTracker.getTracker("AutoclickerML") > 2){

                            data.mitigationTracker.levelUp("AutoclickerML")

                        }

                        if (data.bufferTracker.getTracker("AutoclickerML") > 3){

                            data.mitigationTracker.levelUp("AutoclickerML")

                        }

                        if (data.bufferTracker.getTracker("AutoclickerML") > 4){

                            data.mitigationTracker.levelUp("AutoclickerML")

                            data.alert(
                                "Autoclicker",
                                "ML",
                                "${buildDescription(feature)} (Confidence: ${"%.0f".format(confidence)}%) [buffer: ${"%.1f".format(data.bufferTracker.getTracker("AutoclickerML"))}]"
                            )

                            data.bufferTracker.register("AutoclickerML", 0.0)
                            data.mitigationTracker.reset("AutoclickerML")
                        }
                    }else {
                        data.bufferTracker.register("AutoclickerML", (data.bufferTracker.getTracker("AutoclickerML") - 0.2))
                    }



                    data.clickTracker.clear()
                }

            }

        }, 0L, 100L)

    }

    private fun buildDescription(f: AutoClickerFeatures): String {
        val reasons = mutableListOf<String>()

        if (f.entropy < 1.35)
            reasons += "low click entropy"

        if (f.intervalStd < 3.5)
            reasons += "very consistent intervals"

        if (f.lag1Autocorrelation > 0.92)
            reasons += "repeating click pattern"

        if (f.cps >= 17.5)
            reasons += "high CPS (${String.format("%.1f", f.cps)})"

        if (f.medianInterval < 58)
            reasons += "median interval ${f.medianInterval.toInt()}ms"

        if (f.kurtosisInterval > 5.0)
            reasons += "unnatural interval distribution"

        return if (reasons.isEmpty()) {
            "abnormal clicking behaviour detected"
        } else {
            reasons.joinToString(", ")
        }
    }

}