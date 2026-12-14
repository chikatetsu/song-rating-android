package com.example.songrating

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.songrating.network.ApiService
import kotlin.concurrent.thread
import kotlin.math.roundToInt

class SongActivity : AppCompatActivity() {
    private lateinit var songTitle: TextView
    private lateinit var songGraphRanks: TextView
    private lateinit var songEloRank: TextView
    private lateinit var songEloScore: TextView
    private lateinit var songNbUpvotes: TextView
    private lateinit var songNbDownvotes: TextView
    private lateinit var songCertitude: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.song_activity)

        songTitle = findViewById(R.id.songTitle)
        songGraphRanks = findViewById(R.id.songGraphRanks)
        songEloRank = findViewById(R.id.songEloRank)
        songEloScore = findViewById(R.id.songEloScore)
        songNbUpvotes = findViewById(R.id.songNbUpvotes)
        songNbDownvotes = findViewById(R.id.songNbDownvotes)
        songCertitude = findViewById(R.id.songCertitude)

        val songName = intent.getStringExtra("song_name")
        if (songName == null) {
            finish()
            return
        }

        songTitle.text = songName
        loadSongInfos(songName)
    }

    private fun loadSongInfos(songName: String) {
        thread {
            val result = ApiService.getSongInfos(songName)

            runOnUiThread {
                result.onSuccess { songInfo ->
                    songTitle.text = songName
                    songGraphRanks.text = songInfo.graphRank.toString()
                    songEloRank.text = songInfo.eloRank.toString()
                    songEloScore.text = songInfo.eloScore.roundToInt().toString()
                    songNbUpvotes.text = songInfo.nbUpvotes.toString()
                    songNbDownvotes.text = songInfo.nbDownvotes.toString()
                    songCertitude.text = songInfo.certitude.toString()
                }.onFailure { error ->
                    Toast.makeText(
                        this,
                        "Erreur : ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
