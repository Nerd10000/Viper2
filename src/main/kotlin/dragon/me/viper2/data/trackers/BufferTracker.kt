package dragon.me.viper2.data.trackers

import kotlin.math.max
import kotlin.math.min

class BufferTracker {

    private val tracker: MutableMap<String, Double> = mutableMapOf()


    fun register(name: String, value: Double) {

        tracker[name] = max(value, 0.0)

    }

    fun getTracker(name: String) : Double = tracker[name] ?: 0.0

}