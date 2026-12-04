package com.babunator.scanner

import android.content.Context

object TrackedRuns {

    private const val P = "tracked_runs"
    private const val KEY = "ids"

    @Synchronized
    fun isTracked(
        context: Context,
        runId: Long
    ): Boolean {
        return read(context).contains(runId.toString())
    }

    @Synchronized
    fun mark(
        context: Context,
        runId: Long
    ) {
        val ids = read(context)
            .mapNotNull { it.toLongOrNull() }
            .toMutableSet()

        ids.add(runId)

        // Keep only the newest 500 so this list never grows without limit.
        val kept = ids
            .sortedDescending()
            .take(500)
            .map { it.toString() }
            .toSet()

        context
            .getSharedPreferences(P, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY, kept)
            .apply()
    }

    private fun read(context: Context): Set<String> {
        return context
            .getSharedPreferences(P, Context.MODE_PRIVATE)
            .getStringSet(KEY, emptySet())
            ?: emptySet()
    }
}
