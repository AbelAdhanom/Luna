package com.example.abwatertrackingapp.service.tile

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.example.abwatertrackingapp.WaterTrackingApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class WaterQuickTileService : TileService() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())

    override fun onClick() {
        super.onClick()
        val repository = WaterTrackingApp.instance.repository
        serviceScope.launch {
            repository.logWater(250, "Quick Tile Log")
            updateTileState()
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        tile.state = Tile.STATE_ACTIVE
        tile.label = "Log +250ml"
        tile.updateTile()
    }
}
