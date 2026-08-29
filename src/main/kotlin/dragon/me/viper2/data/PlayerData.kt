package dragon.me.viper2.data

import dragon.me.viper2.data.trackers.ClickTracker

class PlayerData(){

    val clickTracker: ClickTracker = ClickTracker()

    val movementSnapshots: ArrayDeque<PlayerSnapshot> = ArrayDeque()

}
