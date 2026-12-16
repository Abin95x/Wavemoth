package com.wavemoth.app

import android.os.Looper
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ShuffleOrder
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wavemoth.app.FakePlayer.Companion.song
import com.wavemoth.app.playback.Shuffler
import com.wavemoth.app.playback.toMediaItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class ShufflerTest {

    @Test
    fun turningShuffleOffKeepsEveryTimelineConsistentWithThePlayingSong() {
        val songs = (1..8).map { song(it) }
        val player = ExoPlayer.Builder(ApplicationProvider.getApplicationContext()).build()
        player.setShuffleOrder(ShuffleOrder.UnshuffledShuffleOrder(0))
        player.setMediaItems(songs.map { it.toMediaItem() }, 5, 0)
        player.addListener(Shuffler(player))

        // Like MediaSession: pairs each timeline event with the player's current song index.
        // An index past the end of that timeline is what crashed the app.
        val bad = mutableListOf<String>()
        player.addListener(object : Player.Listener {
            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                val i = player.currentMediaItemIndex
                if (i >= timeline.windowCount) bad += "index $i in a timeline of ${timeline.windowCount}"
            }
        })
        val ids = { (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId } }
        val idle = { shadowOf(Looper.getMainLooper()).idle() }

        player.shuffleModeEnabled = true
        idle()
        assertEquals(songs[5].id, player.currentMediaItem?.mediaId)
        assertEquals(0, player.currentMediaItemIndex)
        assertEquals(songs.map { it.id }.sorted(), ids().sorted())

        player.shuffleModeEnabled = false
        idle()
        assertTrue(bad.joinToString(), bad.isEmpty())
        assertEquals(songs.map { it.id }, ids())
        assertEquals(5, player.currentMediaItemIndex)
        player.release()
    }
}
