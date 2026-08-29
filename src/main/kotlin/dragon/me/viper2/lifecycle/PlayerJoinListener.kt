package dragon.me.viper2.lifecycle

import dragon.me.viper2.repos.PlayerDataRepo
import org.apache.maven.artifact.repository.metadata.Plugin
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent

class PlayerJoinListener : Listener {

    private lateinit var repo: PlayerDataRepo

    constructor(repo: PlayerDataRepo) {

        this.repo = repo
    }

    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {

        repo.get(event.player.uniqueId)

    }

    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {

        repo.remove(event.player.uniqueId)
    }

}