package com.albaniyzaria.audio.playback

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.albaniyzaria.audio.model.AudioTrack
import com.google.common.util.concurrent.ListenableFuture

/**
 * Small MediaController wrapper. Keep this instance for the lifetime of the app UI.
 * The MediaSessionService owns the player so playback can continue outside the Activity.
 */
class PlayerController(context: Context) {
    private val appContext = context.applicationContext
    private val sessionToken = SessionToken(
        appContext,
        ComponentName(appContext, AudioPlaybackService::class.java)
    )
    private val controllerFuture: ListenableFuture<MediaController> =
        MediaController.Builder(appContext, sessionToken).buildAsync()

    fun play(track: AudioTrack) {
        if (!controllerFuture.isDone) return
        val controller = controllerFuture.get()
        controller.setMediaItem(
            MediaItem.Builder()
                .setUri(track.audioUrl)
                .setMediaId(track.id)
                .setMediaMetadata(
                    androidx.media3.common.MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.reciter)
                        .build()
                )
                .build()
        )
        controller.prepare()
        controller.play()
    }

    fun toggle() {
        if (controllerFuture.isDone) {
            val controller = controllerFuture.get()
            if (controller.isPlaying) controller.pause() else controller.play()
        }
    }

    fun release() {
        MediaController.releaseFuture(controllerFuture)
    }
}
