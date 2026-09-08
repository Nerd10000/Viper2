package dragon.me.viper2.lifecycle

import dragon.me.viper2.Viper2
import dragon.me.viper2.features.autoclicker.AutoClickerFeatureExtractor
import dragon.me.viper2.features.autoclicker.AutoClickerFeatures

import dragon.me.viper2.ml.internet.MlConnection
import dragon.me.viper2.repos.PlayerDataRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

import org.bukkit.Bukkit
import smile.data.DataFrame

object AutoClickerCheckLifecycle  {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    fun lifecycle(repo: PlayerDataRepo) {

        val task = Bukkit.getScheduler().runTaskTimerAsynchronously(Viper2.plugin, Runnable {
            //Viper2.plugin.logger.info { "Hello from check lifecycle!" }
            for ((uuid, data) in repo.repository) {

                if (data.clickTracker.timestamps().isEmpty()) continue

                if ((System.currentTimeMillis() - data.clickTracker.timestamps().first()) >= 5_000L) {

                    if (data.clickTracker.timestamps().size < 10) continue

                    scope.launch {
                        val feature = AutoClickerFeatureExtractor()
                            .extract(data.clickTracker.consume())

                        val tuple = DataFrame.of(
                            arrayOf(feature.toArray()),
                            "cps",
                            "meanInterval",
                            "intervalStd",
                            "intervalVariance",
                            "maxInterval",
                            "lag1Autocorrelation",
                            "entropy",
                            "medianInterval",
                            "skewness",
                            "kurtosisInterval",
                            "coefficientOfVariation",
                            "quantizaton_1ms",
                            "quantizaton_2ms",
                            "quantizaton_5ms",
                            ""
                        )



                        try {
                            val result = MlConnection.sendAutoClickerRequest(feature)

                            if (result.prediction.lowercase().equals("cheat")){
                                data.bufferTracker.incrementTracker("AutoclickerML")

                                if (data.bufferTracker.getTracker("AutoclickerML") > 3){
                                    data.alert(
                                        "Autoclicker",
                                        "ML",
                                        "${buildDescription(feature)} [buffer: ${
                                            "%.1f".format(
                                                data.bufferTracker.getTracker("AutoclickerML")
                                            )
                                        }]"
                                    )
                                    data.bufferTracker.reset("AutoclickerML")
                                }
                            }else {
                                data.bufferTracker.decrementTracker("AutoclickerML", .23)
                            }

                        } catch (e: Exception){

                            Viper2.Companion.plugin.logger.warning("[Cloud] Failed to communicate with the computing server! Check the 'cloud-key' and the 'cloud-url' and restart the server! Detailed Error: ${e.message}")

                        }



                    }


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