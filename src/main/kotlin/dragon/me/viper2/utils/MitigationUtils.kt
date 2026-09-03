package dragon.me.viper2.utils

import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player

object MitigationUtils {

    fun applyDamage(player: Player, entity: Entity?, damage: Double) {

        val livingEntity = entity as? LivingEntity ?: return
        livingEntity.damage(damage)


    }
}