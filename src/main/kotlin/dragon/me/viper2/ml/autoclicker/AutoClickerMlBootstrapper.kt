package dragon.me.viper2.ml.autoclicker

import dragon.me.viper2.Viper2
import dragon.me.viper2.features.autoclicker.AutoClickerFeatures
import org.bukkit.scheduler.BukkitTask
import smile.classification.RandomForest
import smile.data.Tuple
import smile.data.type.StructType
import java.io.File
import java.io.FileInputStream
import java.io.ObjectInputStream

object AutoClickerMlBootstrapper {

    lateinit var model: RandomForest

    fun load(){
        model = ObjectInputStream(
            FileInputStream(File(Viper2.plugin.dataFolder, "autoclicker-v1.model"))
        ).use {
            it.readObject() as RandomForest
        }
    }


}