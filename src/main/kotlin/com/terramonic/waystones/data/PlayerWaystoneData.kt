package com.terramonic.waystones.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.persistence.PersistentDataType

object PlayerWaystoneData {
    private val gson = Gson()
    // In Nova 0.10.0+ namespaces should match the plugin id, usually "nova" or the addon id.
    // "waystones" is unique enough.
    @Suppress("DEPRECATION")
    private val KEY = NamespacedKey("terrawaystones", "saved_list")
    
    private val selectedDestinations = mutableMapOf<java.util.UUID, SavedWaystone>()

    fun getSelectedDestination(player: Player): SavedWaystone? {
        return selectedDestinations[player.uniqueId]
    }

    fun setSelectedDestination(player: Player, waystone: SavedWaystone?) {
        if (waystone == null) {
            selectedDestinations.remove(player.uniqueId)
        } else {
            selectedDestinations[player.uniqueId] = waystone
        }
    }

    fun getSavedWaystones(player: Player): MutableList<SavedWaystone> {
        val json = player.persistentDataContainer.get(KEY, PersistentDataType.STRING) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<MutableList<SavedWaystone>>() {}.type
            gson.fromJson(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun saveWaystones(player: Player, list: List<SavedWaystone>) {
        val json = gson.toJson(list)
        player.persistentDataContainer.set(KEY, PersistentDataType.STRING, json)
    }

    fun addWaystone(player: Player, waystone: SavedWaystone) {
        val list = getSavedWaystones(player)
        // Ensure no duplicates
        list.removeAll { it.worldName == waystone.worldName && it.x == waystone.x && it.y == waystone.y && it.z == waystone.z }
        list.add(waystone)
        saveWaystones(player, list)
    }

    fun removeWaystone(player: Player, worldName: String, x: Int, y: Int, z: Int) {
        val list = getSavedWaystones(player)
        val initialSize = list.size
        list.removeAll { it.worldName == worldName && it.x == x && it.y == y && it.z == z }
        if (list.size < initialSize) {
            saveWaystones(player, list)
        }
    }

    fun removeWaystoneFromAllOnline(worldName: String, x: Int, y: Int, z: Int) {
        for (player in org.bukkit.Bukkit.getOnlinePlayers()) {
            removeWaystone(player, worldName, x, y, z)
            val selected = getSelectedDestination(player)
            if (selected != null && selected.worldName == worldName && selected.x == x && selected.y == y && selected.z == z) {
                setSelectedDestination(player, null)
            }
        }
    }
}
