package com.northfield.shotdial

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.shotdial.ui.ShotDialRoot
import com.northfield.shotdial.ui.ShotDialViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ShotDialViewModel by viewModels {
        ShotDialViewModel.Factory(application as ShotDialApp)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            viewModel.handleLaunchAction(intent?.action)
        }
        setContent {
            ShotDialRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleLaunchAction(intent.action)
    }

    companion object {
        const val ACTION_INSTANT_TIMER = "com.northfield.shotdial.INSTANT_TIMER"
        const val ACTION_OPEN_COMPASS = "com.northfield.shotdial.OPEN_COMPASS"
    }
}
