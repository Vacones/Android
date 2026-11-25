package com.example.vacones.data.local

import android.content.Context

/** Ajustes locales que no son secretos: qué guías ya vio el usuario y el rancho que eligió. */
class AppPreferences(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("vacones_prefs", Context.MODE_PRIVATE)

    var tutorialSeen: Boolean
        get() = prefs.getBoolean(KEY_TUTORIAL, false)
        set(value) { prefs.edit().putBoolean(KEY_TUTORIAL, value).apply() }

    var captureGuideSeen: Boolean
        get() = prefs.getBoolean(KEY_CAPTURE_GUIDE, false)
        set(value) { prefs.edit().putBoolean(KEY_CAPTURE_GUIDE, value).apply() }

    /** Rancho activo compartido por todas las pestañas. */
    var selectedRanchId: String?
        get() = prefs.getString(KEY_RANCH, null)
        set(value) { prefs.edit().putString(KEY_RANCH, value).apply() }

    /** Devuelve el rancho guardado si sigue en la lista, o el primero. */
    fun pickRanch(current: String?, available: List<String>): String? =
        chooseRanch(current, selectedRanchId, available)

    companion object {
        fun chooseRanch(current: String?, saved: String?, available: List<String>): String? =
            listOf(current, saved).firstOrNull { it != null && it in available } ?: available.firstOrNull()

        private const val KEY_TUTORIAL = "tutorial_seen"
        private const val KEY_CAPTURE_GUIDE = "capture_guide_seen"
        private const val KEY_RANCH = "selected_ranch_id"
    }
}
