package dragon.me.viper2

import dragon.me.viper2.data.trackers.ClickTracker
import dragon.me.viper2.features.autoclicker.AutoClickerFeatureExtractor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AutoClickerTest {

    @Test
    fun `calculates mean click interval`() {
        val tracker = ClickTracker()

        tracker.register(1000)
        tracker.register(1050)
        tracker.register(1100)

        val features = AutoClickerFeatureExtractor()
            .extract(tracker)

        assertEquals(50.0, features.meanInterval)
    }

}