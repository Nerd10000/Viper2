package dragon.me.viper2.data.trackers

import jdk.internal.net.http.common.OperationTrackers

class ClickTracker {

    private val tracker: ArrayDeque<Long> = ArrayDeque()

    fun register(time: Long){

        tracker.addLast(time)

    }

    fun getCps(now: Long): Double {

        while (tracker.isNotEmpty() && (now - tracker.first()) > 1000) {

            tracker.removeFirst()

        }
        return tracker.size.toDouble()
    }

    fun timestamps(): List<Long> {

        return tracker;

    }

    fun clear(){
        tracker.clear()
    }
}