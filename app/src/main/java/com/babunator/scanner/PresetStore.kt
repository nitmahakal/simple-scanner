package com.babunator.scanner

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ScanPreset(
    val id: Long,
    val name: String,
    val configJson: String,
    val autoRun: Boolean
)

object PresetStore {

    private const val P = "scan_presets"
    private const val KEY = "list"

    @Synchronized
    fun all(context: Context): List<ScanPreset> {
        val sp = context.getSharedPreferences(P, Context.MODE_PRIVATE)
        val raw = sp.getString(KEY, null) ?: return emptyList()

        return try {
            val arr = JSONArray(raw)
            val out = mutableListOf<ScanPreset>()

            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val cfg = o.optString("config", "")
                if (cfg.isEmpty()) continue

                out += ScanPreset(
                    id = o.optLong("id", 0L),
                    name = o.optString("name", "Preset"),
                    configJson = cfg,
                    autoRun = o.optBoolean("auto", false)
                )
            }

            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun autoRunPresets(context: Context): List<ScanPreset> {
        return all(context).filter { it.autoRun }
    }

    @Synchronized
    fun add(
        context: Context,
        name: String,
        cfg: ScanConfig
    ): ScanPreset {
        val list = all(context).toMutableList()

        val nextId = (list.maxOfOrNull { it.id } ?: 0L) + 1L

        val preset = ScanPreset(
            id = nextId,
            name = name.trim().ifEmpty { "Preset $nextId" },
            configJson = ScanConfigStore.toJson(cfg),
            autoRun = false
        )

        list += preset
        write(context, list)

        return preset
    }

    @Synchronized
    fun setAutoRun(
        context: Context,
        id: Long,
        enabled: Boolean
    ) {
        val list = all(context).map {
            if (it.id == id) it.copy(autoRun = enabled) else it
        }

        write(context, list)
    }

    @Synchronized
    fun delete(
        context: Context,
        id: Long
    ) {
        write(
            context,
            all(context).filter { it.id != id }
        )
    }

    private fun write(
        context: Context,
        list: List<ScanPreset>
    ) {
        val arr = JSONArray()

        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("name", it.name)
                    .put("config", it.configJson)
                    .put("auto", it.autoRun)
            )
        }

        context
            .getSharedPreferences(P, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, arr.toString())
            .apply()
    }
}
