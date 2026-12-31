package com.terramonic.waystones.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.bukkit.Location
import com.terramonic.waystones.TerraWaystonesAddon
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import java.io.File

@Init(stage = InitStage.PRE_PACK)
object WaystoneManager {
    private val gson = Gson()
    private val file by lazy { TerraWaystonesAddon.dataFolder.resolve("data/registrations.json").toFile() }
    
    // Key: "worldName;x;y;z", Value: Int (Registration count)
    private val registrations = mutableMapOf<String, Int>()

    init {
        if (!file.exists()) {
            file.parentFile.mkdirs()
            save()
        } else {
            try {
                val type = object : TypeToken<MutableMap<String, Int>>() {}.type
                val data = gson.fromJson<MutableMap<String, Int>>(file.readText(), type)
                if (data != null) {
                    registrations.putAll(data)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun save() {
        try {
            file.writeText(gson.toJson(registrations))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun locKey(loc: Location): String {
        return "${loc.world?.name};${loc.blockX};${loc.blockY};${loc.blockZ}"
    }

    fun getRegistrations(loc: Location): Int {
        return registrations[locKey(loc)] ?: 0
    }

    fun incrementRegistration(loc: Location) {
        registrations[locKey(loc)] = getRegistrations(loc) + 1
        save()
    }

    fun decrementRegistration(loc: Location) {
        val count = getRegistrations(loc)
        if (count > 0) {
            registrations[locKey(loc)] = count - 1
            save()
        }
    }
}
