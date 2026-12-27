package com.retrobeats.app

import android.app.Application
import com.retrobeats.app.player.PlayerManager

class RetroBeatsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PlayerManager.init(this)
    }
}
