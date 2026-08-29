package dragon.me.viper2.lifecycle

import dragon.me.viper2.repos.PlayerDataRepo
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.player.PlayerInteractEvent


class PlayerInteractionListener : Listener{

    private lateinit var repo: PlayerDataRepo

    constructor(repo: PlayerDataRepo) {

        this.repo = repo
    }

    @EventHandler
    fun onPlayerInteraction(event: EntityDamageByEntityEvent) {

        if (event.damager is Player) {

            val data = repo.get(event.damager.uniqueId)

            data.clickTracker.register(System.currentTimeMillis())

        }

    }
}