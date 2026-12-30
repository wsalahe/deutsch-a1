package com.wsalahe.deutscha1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.wsalahe.deutscha1.audio.AudioPlayer
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.ui.AppRoot
import com.wsalahe.deutscha1.ui.theme.AppTheme

class MainActivity : ComponentActivity() {

    private lateinit var audio: AudioPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = ContentRepo(applicationContext)
        val store = ProgressStore(applicationContext)
        audio = AudioPlayer(applicationContext)
        setContent {
            AppTheme(dark = store.darkMode) {
                AppRoot(repo = repo, store = store, audio = audio)
            }
        }
    }

    override fun onDestroy() {
        if (::audio.isInitialized) audio.release()
        super.onDestroy()
    }
}
