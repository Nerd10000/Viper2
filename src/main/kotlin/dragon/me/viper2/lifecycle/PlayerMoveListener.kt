package dragon.me.viper2.lifecycle

import dragon.me.viper2.data.PlayerData
import dragon.me.viper2.data.PlayerSnapshot
import dragon.me.viper2.repos.PlayerDataRepo
import dragon.me.viper2.utils.MathHelper
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerMoveEvent

class PlayerMoveListener : Listener {

    private lateinit var repo: PlayerDataRepo

    constructor(repo: PlayerDataRepo) {

        this.repo = repo
    }

    @EventHandler
    fun onPlayerMove(event: PlayerMoveEvent) {

        val mathHelper = MathHelper()

        val data: PlayerData = repo.get(event.player.uniqueId)

        val snapshot: PlayerSnapshot = PlayerSnapshot(

            tick = SelfTickerTimer.currentTick,

            x = event.to.x,
            y = event.to.y,
            z = event.to.z,

            yaw = event.to.yaw,
            pitch = event.to.pitch,

            deltaX = event.to.x - event.from.x,
            deltaY = event.to.y - event.from.y,
            deltaZ = event.to.z - event.from.z,
            deltaPitch = event.to.pitch - event.from.pitch,

            deltaYaw = mathHelper.angleDelta(event.to.yaw, event.from.yaw)
            )

        data.movementSnapshots.add(snapshot)

    }
}