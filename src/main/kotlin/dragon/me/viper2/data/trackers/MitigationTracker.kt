package dragon.me.viper2.data.trackers

import com.google.common.primitives.Chars.min
import kotlin.math.max
import kotlin.math.min

class MitigationTracker {

    private val tracker: MutableMap<String, Int> = mutableMapOf()


    /*
    0 LEVEL -> NO ACTIONS
    1 LEVEL -> LENIENT ACTIONS (damage reduction)
    2 LEVEL -> STRONG ACTIONS (
    3 LEVEL -> AGGRESSIVE ACTIONS

     */

    fun levelUp(name: String) {

        val level = tracker.computeIfAbsent(name) { 0 }

        tracker[name] = min(3, level+1)
    }

    fun levelDown(name: String) {
        val level = tracker.computeIfAbsent(name) { 0 }
        tracker[name] = max(0, level -1)
    }


    fun level(name: String) : Int {


        return tracker[name]!!
    }

    fun reset(name: String) {
        tracker[name] = 0
    }
}