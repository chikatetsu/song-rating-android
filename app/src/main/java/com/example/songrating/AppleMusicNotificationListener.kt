@file:Suppress("MissingPermission")

package com.example.songrating

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import android.widget.Toast
import com.example.songrating.network.ApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.concurrent.thread

class AppleMusicNotificationListener : NotificationListenerService() {
    var lastSong = ""
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Show the vote notification if Apple Music is open */
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.apple.android.music") return

        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: return
        val artist = extras.getString("android.text") ?: return
        if (title.isEmpty() || artist.isEmpty() || title == "Téléchargement...") return

        val currentSong = formatSong(title, artist)
        Log.v("AppleMusicNotificationListener", currentSong)

        val previousSong = lastSong
        lastSong = currentSong

        if (previousSong.isEmpty() || previousSong == currentSong) return

        val context = applicationContext

        scope.launch {
            val result = ApiService.getStatusBetweenSongs(previousSong, currentSong)
            Log.d("AppleMusicNotificationListener", result.toString())

            result.fold(
                onSuccess = { status ->
                    if (status.isCompared) {
                        Log.d("AppleMusicNotificationListener", status.toString())
                        MusicNotifier.showSuccessNotification(
                            context, previousSong, currentSong, status.message
                        )
                    } else {
                        Log.d("AppleMusicNotificationListener", status.toString())
                        MusicNotifier.showVoteNotification(context, previousSong, currentSong)
                    }
                },
                onFailure = {
                    // 404 (musique introuvable) ou erreur réseau -> on propose le vote
                    Log.e("AppleMusicNotificationListener", it.toString())
                    MusicNotifier.showVoteNotification(context, previousSong, currentSong)
                }
            )
        }
    }

    /** If Apple Music is closed, remove the notification */
    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        if (pkg == "com.apple.android.music") {
            MusicNotifier.removeNotification(this)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    /** Use the correct format for the song title */
    fun formatSong(title: String, artist: String): String {
        val formattedTitle = title.replace(" \uD83C\uDD74", "")
        return "$formattedTitle - $artist"
    }
}
