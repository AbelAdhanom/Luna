package com.example.abwatertrackingapp.utils

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SoundHelper {

    fun playGoalReachedApplauseSound() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 90)
                
                // Play celebratory victory fanfare & rhythm
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                delay(140)
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
                delay(140)
                toneGen.startTone(ToneGenerator.TONE_PROP_PROMPT, 150)
                delay(170)
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 250)
                
                delay(300)
                toneGen.release()
            } catch (e: Exception) {
                // Ignore audio errors gracefully
            }
        }
    }
}
