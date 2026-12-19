package io.github.sobakintech.nodoze

import android.content.Context
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.edit
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NodozeTileService : TileService() {

    private val scope = MainScope()
    private var updates: Job? = null

    override fun onTileAdded() = setTileAdded(this, true)

    override fun onTileRemoved() = setTileAdded(this, false)

    override fun onStartListening() {
        updates?.cancel()
        updates = scope.launch {
            AwakeService.running.collect { running ->
                qsTile?.run {
                    state = if (running) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                    updateTile()
                }
            }
        }
    }

    override fun onStopListening() {
        updates?.cancel()
    }

    override fun onClick() = AwakeService.toggle(this)

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val KEY_ADDED = "tile_added"

        private fun prefs(context: Context) =
            context.getSharedPreferences("tile", Context.MODE_PRIVATE)

        fun isTileAdded(context: Context) = prefs(context).getBoolean(KEY_ADDED, false)

        fun setTileAdded(context: Context, added: Boolean) =
            prefs(context).edit { putBoolean(KEY_ADDED, added) }
    }
}
