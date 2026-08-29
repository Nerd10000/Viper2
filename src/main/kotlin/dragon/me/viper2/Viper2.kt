package dragon.me.viper2

import dragon.me.viper2.data.trackers.ClickTracker
import dragon.me.viper2.features.autoclicker.AutoClickerFeatureExtractor
import dragon.me.viper2.lifecycle.SelfTickerTimer
import org.bukkit.plugin.java.JavaPlugin

class Viper2 : JavaPlugin() {

    companion object {
        lateinit var plugin: Viper2
    }

    override fun onEnable() {
        // Plugin startup logic
        SelfTickerTimer.startTicking()
        plugin = this
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }


}
