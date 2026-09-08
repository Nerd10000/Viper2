package dragon.me.viper2.data.trackers

import kotlin.math.max
import kotlin.math.min

class BufferTracker {

    private val tracker: MutableMap<String, Double> = mutableMapOf()

    @Synchronized
    fun register(name: String, value: Double) {

        tracker[name] = max(value, 0.0)

    }

    fun getTracker(name: String) : Double = tracker[name] ?: 0.0

    @Synchronized
    fun incrementTracker(name: String) {
        tracker[name] = tracker[name]?.plus(1) ?: 0.0
    }
    @Synchronized
    fun decrementTracker(name: String, value: Double) {
        tracker[name]?.minus(value) ?: 0.0 //BUG! This can become negative and be useless!
    }

    @Synchronized
    fun reset(name: String){
        tracker[name] = 0.0
    }
}