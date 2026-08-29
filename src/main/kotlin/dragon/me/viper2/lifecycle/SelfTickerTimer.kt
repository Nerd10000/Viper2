package dragon.me.viper2.lifecycle

import dragon.me.viper2.Viper2
import org.bukkit.Bukkit
import org.bukkit.scheduler.BukkitTask

class SelfTickerTimer {

    companion object {

        var currentTick: Long = 1


        fun startTicking(){

            Bukkit.getScheduler().runTaskTimer(Viper2.plugin, Runnable{

                currentTick++


            }, 0, 1L)

        }

    }
}