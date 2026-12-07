package com.nexus.learning

import android.content.Context

/**
 * Stores student-configured exam calendar settings locally.
 * No regional Gaokao date is assumed or hard-coded.
 */
class ExamProfileStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "nexus_exam_profile",
        Context.MODE_PRIVATE
    )

    var examDateMillis: Long
        get() = preferences.getLong("exam_date_millis", 0L)
        set(value) { preferences.edit().putLong("exam_date_millis", value).apply() }
}
