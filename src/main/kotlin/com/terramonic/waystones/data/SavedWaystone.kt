package com.terramonic.waystones.data

import org.bukkit.Location
import org.bukkit.Bukkit

data class SavedWaystone(
    var name: String,
    val worldName: String,
    val x: Int,
    val y: Int,
    val z: Int
) {
    fun getLocation(): Location? {
        val world = Bukkit.getWorld(worldName) ?: return null
        return Location(world, x.toDouble(), y.toDouble(), z.toDouble())
    }
}
