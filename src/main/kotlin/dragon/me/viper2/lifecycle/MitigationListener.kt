package dragon.me.viper2.lifecycle

import com.github.retrooper.packetevents.event.PacketListener
import com.github.retrooper.packetevents.event.PacketReceiveEvent
import com.github.retrooper.packetevents.protocol.packettype.PacketType
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAttack
import dragon.me.viper2.Viper2
import dragon.me.viper2.data.PlayerData
import dragon.me.viper2.utils.MitigationUtils
import io.github.retrooper.packetevents.util.SpigotConversionUtil
import org.bukkit.entity.Entity
import org.bukkit.entity.Player

class MitigationListener : PacketListener {

    override fun onPacketReceive(event: PacketReceiveEvent?) {

        if (event == null) return


        if (event.packetType == PacketType.Play.Client.ATTACK) {

            val data = Viper2.dataRepo.get(event.user.uuid)

            val wrapper = WrapperPlayClientAttack(event)

            val player = event.getPlayer<Player>()
            val entity: Entity? = SpigotConversionUtil.getEntityById(player.world, wrapper.entityId)

            if (entity != null) return
            when (data.mitigationTracker.level("AutoclickerML")){

                0 -> {}

                1 -> {

                    MitigationUtils.applyDamage(
                        player, entity,
                        damage = 1.0
                    )
                    event.isCancelled = true

                }

                2 -> {

                    MitigationUtils.applyDamage(
                        player, entity,
                        damage = 0.5
                    )
                    event.isCancelled = true
                }

                3 -> {

                    MitigationUtils.applyDamage(
                        player, entity,
                        damage = 0.1
                    )
                    event.isCancelled = true
                }
            }



        }

    }
}