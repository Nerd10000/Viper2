package dragon.me.viper2

import com.github.retrooper.packetevents.PacketEvents
import com.github.retrooper.packetevents.event.PacketListener
import com.github.retrooper.packetevents.event.PacketListenerPriority
import dragon.me.viper2.data.trackers.ClickTracker
import dragon.me.viper2.features.autoclicker.AutoClickerFeatureExtractor
import dragon.me.viper2.lifecycle.AttackPacketListener
import dragon.me.viper2.lifecycle.AutoClickerCheckLifecycle
import dragon.me.viper2.lifecycle.MitigationListener
import dragon.me.viper2.lifecycle.PlayerJoinListener
import dragon.me.viper2.lifecycle.SelfTickerTimer
import dragon.me.viper2.ml.autoclicker.AutoClickerMlBootstrapper
import dragon.me.viper2.repos.PlayerDataRepo
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder
import org.bukkit.plugin.java.JavaPlugin

class Viper2 : JavaPlugin() {



    companion object {
        lateinit var dataRepo: PlayerDataRepo
        lateinit var plugin: Viper2
    }

    override fun onEnable() {
        // Plugin startup logic
        plugin = this
        saveDefaultConfig()
        SelfTickerTimer.startTicking()

        dataRepo = PlayerDataRepo()
        AutoClickerMlBootstrapper.load()

        server.pluginManager.registerEvents(PlayerJoinListener(dataRepo), this)

        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this))
        PacketEvents.getAPI().load()

        PacketEvents.getAPI().eventManager.registerListener(AttackPacketListener(dataRepo), PacketListenerPriority.NORMAL)
        PacketEvents.getAPI().eventManager.registerListener(MitigationListener(), PacketListenerPriority.NORMAL)

        PacketEvents.getAPI().init()

        AutoClickerCheckLifecycle.lifecycle(dataRepo)
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }


}
