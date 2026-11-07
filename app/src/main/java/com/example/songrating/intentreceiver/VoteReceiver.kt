package com.example.songrating.intentreceiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.songrating.MusicNotifier
import com.example.songrating.network.ApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class VoteReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val lastSong = intent.getStringExtra("lastSong") ?: return
        val currentSong = intent.getStringExtra("currentSong") ?: return

        val (betterSong, worseSong) = when (intent.action) {
            "VOTE_UP" -> currentSong to lastSong
            "VOTE_DOWN" -> lastSong to currentSong
            else -> return
        }

        MusicNotifier.showLoadingNotification(context)

        CoroutineScope(Dispatchers.IO).launch {
            val result = ApiService.sendVote(betterSong, worseSong)

            result.onSuccess { message ->
                MusicNotifier.showSuccessNotification(context, lastSong, currentSong, message)
            }
            result.onFailure { err ->
                Log.e("SongRating", "Erreur API", err)
                MusicNotifier.showErrorNotification(context, err.message ?: err.toString())
            }
        }
    }
}
