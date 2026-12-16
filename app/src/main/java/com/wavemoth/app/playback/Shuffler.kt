package com.wavemoth.app.playback

import android.os.Handler
import androidx.media3.common.MediaItem
import androidx.media3.common.Player

/** Turns shuffle on and off by reordering the queue, without interrupting the current song. */
class Shuffler(private val player: Player) : Player.Listener {
    /** Song ids in the order they had before shuffle was turned on. */
    var original: List<String> = emptyList()

    private val handler = Handler(player.applicationLooper)

    /**
     * Reorders after this callback returns, not inside it. Changes made inside a listener callback
     * reach the other listeners only afterwards, so MediaSession would pair each in-between queue
     * with the final song index: turning shuffle off put the playing song past the end of a
     * one-song queue and crashed the app.
     */
    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        handler.post { apply(shuffleModeEnabled) }
    }

    private fun apply(shuffleModeEnabled: Boolean) {
        val items = (0 until player.mediaItemCount).map { player.getMediaItemAt(it) }
        if (items.isEmpty()) return
        val order = if (shuffleModeEnabled) {
            original = items.map { it.mediaId }
            QueueOrder.shuffle(items.size, player.currentMediaItemIndex)
        } else {
            QueueOrder.restore(items.map { it.mediaId }, original)
        }
        reorder(items, order)
    }

    /** Swaps every song except the playing one, so playback carries on untouched. */
    private fun reorder(items: List<MediaItem>, order: List<Int>) {
        val current = player.currentMediaItemIndex
        val at = order.indexOf(current)
        if (at < 0) return
        player.removeMediaItems(current + 1, items.size)
        player.removeMediaItems(0, current)
        player.addMediaItems(0, order.subList(0, at).map { items[it] })
        player.addMediaItems(order.subList(at + 1, order.size).map { items[it] })
    }
}
