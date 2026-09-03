package dragon.me.viper2.repos

import dragon.me.viper2.Viper2
import dragon.me.viper2.data.PlayerData
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.Bukkit
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class PlayerDataRepo {

    val repository: ConcurrentHashMap<UUID, PlayerData> = ConcurrentHashMap()

    fun get(player: UUID): PlayerData {

        return repository.computeIfAbsent(player) {
            PlayerData(Bukkit.getPlayer(player)!!.name)
        }

    }

    fun remove(player: UUID) {

        repository.remove(player)

    }






}