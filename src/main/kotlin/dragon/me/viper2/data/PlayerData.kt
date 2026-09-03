package dragon.me.viper2.data

import dragon.me.viper2.Viper2
import dragon.me.viper2.data.trackers.BufferTracker
import dragon.me.viper2.data.trackers.ClickTracker
import dragon.me.viper2.data.trackers.MitigationTracker
import dragon.me.viper2.repos.PlayerDataRepo
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.Bukkit

class PlayerData(val playerName: String){

    val clickTracker: ClickTracker = ClickTracker()

    val movementSnapshots: ArrayDeque<PlayerSnapshot> = ArrayDeque()
    val bufferTracker: BufferTracker = BufferTracker()
    val mitigationTracker: MitigationTracker = MitigationTracker()

    fun alert(name : String,subcategory: String, description: String) {


        for (player in Bukkit.getOnlinePlayers()){



            if (player.hasPermission("viper.alerts")){

                player.sendMessage(MiniMessage.miniMessage().deserialize(
                    "<b><i><color:#7dff9d>Viper</color></i></b> <gray>›</gray> <color:#7dff9d><player></color> <gray>failed</gray> <color:#7dff9d><check></color><gray> (Type: <color:#7dff9d><category></color>) <dark_gray># <description></dark_gray>",
                    Placeholder.parsed("player", playerName),
                    Placeholder.parsed("check", name),
                    Placeholder.parsed("description", description),
                    Placeholder.parsed("category", subcategory )


                    ))
            }
        }
    }

}
