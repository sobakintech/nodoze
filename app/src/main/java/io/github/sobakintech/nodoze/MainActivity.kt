package io.github.sobakintech.nodoze

import android.app.StatusBarManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {

    private var setup by mutableStateOf(Setup.NotAdded)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val versionName = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        setContent {
            val awake by AwakeService.running.collectAsState()
            NodozeTheme {
                SetupScreen(
                    setup = setup,
                    awake = awake,
                    versionName = versionName,
                    onToggle = { AwakeService.toggle(this) },
                    onAddTile = ::requestTile,
                    onOpenBatterySettings = ::openBatterySettings,
                    onOpenSource = ::openSource,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (NodozeTileService.isTileAdded(this)) {
            setup = Setup.Added
        } else if (setup == Setup.Added) {
            setup = Setup.NotAdded
        }
    }

    private fun requestTile() {
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, NodozeTileService::class.java),
            getString(R.string.app_name),
            Icon.createWithResource(this, R.drawable.ic_nodoze),
            mainExecutor,
        ) { result ->
            when (result) {
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED,
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> {
                    NodozeTileService.setTileAdded(this, true)
                    setup = Setup.Added
                }
                else -> setup = Setup.Declined
            }
        }
    }

    private fun openBatterySettings() {
        try {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
            )
        } catch (_: ActivityNotFoundException) {
        }
    }

    private fun openSource() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, getString(R.string.source_url).toUri()))
        } catch (_: ActivityNotFoundException) {
        }
    }
}
