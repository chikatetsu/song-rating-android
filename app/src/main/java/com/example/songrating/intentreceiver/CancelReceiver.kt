package com.example.songrating.intentreceiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.songrating.MusicNotifier

class CancelReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val lastSong = intent.getStringExtra("lastSong") ?: return
        val currentSong = intent.getStringExtra("currentSong") ?: return

        MusicNotifier.showVoteNotification(context, lastSong, currentSong)
    }
}
