package dragon.me.viper2.data

import dragon.me.viper2.data.trackers.ClickTracker

data class PlayerSnapshot(

    val tick: Long,

    val x: Double,
    val y: Double,
    val z: Double,

    val yaw: Float,
    val pitch: Float,

    val deltaX: Double,
    val deltaY: Double,
    val deltaZ: Double,

    val deltaYaw: Float,
    val deltaPitch: Float,



){}
