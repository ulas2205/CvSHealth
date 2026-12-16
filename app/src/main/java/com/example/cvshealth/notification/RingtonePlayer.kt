package com.example.cvshealth.notification

import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri

/** Tam ekran uyarı zil sesi yöneticisi (bildirim aksiyonlarından da durdurulur). */
object RingtonePlayer {

    private var ringtone: Ringtone? = null

    @Synchronized
    fun start(context: Context, soundUriString: String) {
        stop()
        val uri: Uri = if (soundUriString.isNotBlank()) {
            Uri.parse(soundUriString)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        }
        ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)?.apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            try {
                play()
            } catch (_: Exception) {
            }
        }
    }

    @Synchronized
    fun stop() {
        try {
            if (ringtone?.isPlaying == true) ringtone?.stop()
        } catch (_: Exception) {
        }
        ringtone = null
    }
}
