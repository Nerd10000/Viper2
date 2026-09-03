package dragon.me.viper2.lifecycle

import com.github.retrooper.packetevents.event.PacketListener
import com.github.retrooper.packetevents.event.PacketReceiveEvent
import com.github.retrooper.packetevents.protocol.packettype.PacketType
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAttack
import dragon.me.viper2.repos.PlayerDataRepo

class AttackPacketListener : PacketListener {

    private val repo: PlayerDataRepo

    constructor(repo: PlayerDataRepo){

        this.repo = repo
    }


    override fun onPacketReceive(event: PacketReceiveEvent?) {

        if (event!!.packetType == PacketType.Play.Client.ATTACK) {

            val data = repo.get(event.user.uuid)

            data.clickTracker.register(System.currentTimeMillis())

        }


    }
}