package dragon.me.viper2.repos

import dragon.me.viper2.data.PlayerData
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class PlayerDataRepo {

    private val repository: ConcurrentHashMap<UUID, PlayerData> = ConcurrentHashMap()

    fun get(player: UUID): PlayerData {

        return repository.computeIfAbsent(player) {
            PlayerData()
        }

    }

    fun remove(player: UUID) {

        repository.remove(player)

    }






}