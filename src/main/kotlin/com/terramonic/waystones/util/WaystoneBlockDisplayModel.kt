package com.terramonic.waystones.util

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.block.BlockType
import org.bukkit.entity.BlockDisplay
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.util.Transformation
import org.joml.AxisAngle4f
import org.joml.Vector3f
import java.util.UUID

object WaystoneBlockDisplayModel {

    fun spawn(
        id: UUID,
        baseLocation: Location,
        connectorBlockType: BlockType = BlockType.SMOOTH_STONE
    ): List<Entity> = listOf(
        // 1. Narrow Neck on bottom
        createBlockDisplay(
            id, baseLocation, connectorBlockType,
            offsetX = 0.15625f, offsetY = 0.5f, offsetZ = 0.15625f,
            scaleX = 0.6875f, scaleY = 0.6875f, scaleZ = 0.6875f
        ),
        // 2. Wide Neck on top of narrow neck
        createBlockDisplay(
            id, baseLocation, connectorBlockType,
            offsetX = 0.0625f, offsetY = 0.8125f, offsetZ = 0.0625f,
            scaleX = 0.875f, scaleY = 0.875f, scaleZ = 0.875f
        ),
        // 3. Crown piece
        createBlockDisplay(
            id, baseLocation, connectorBlockType,
            offsetX = 0.125f, offsetY = 1.4375f, offsetZ = 0.125f,
            scaleX = 0.75f, scaleY = 0.75f, scaleZ = 0.75f
        )
    )

    fun spawnEnergy(
        id: UUID,
        baseLocation: Location
    ): List<Entity> = listOf(
        // 1. Chiseled Copper Narrow Neck
        createBlockDisplay(
            id, baseLocation, BlockType.CHISELED_COPPER,
            offsetX = 0.15625f, offsetY = 0.5f, offsetZ = 0.15625f,
            scaleX = 0.6875f, scaleY = 0.6875f, scaleZ = 0.6875f
        ),
        // 2. Cut Copper Wide Collar
        createBlockDisplay(
            id, baseLocation, BlockType.CUT_COPPER,
            offsetX = 0.0625f, offsetY = 0.8125f, offsetZ = 0.0625f,
            scaleX = 0.875f, scaleY = 0.875f, scaleZ = 0.875f
        ),
        // 3. Cut Copper Crown Cap
        createBlockDisplay(
            id, baseLocation, BlockType.CUT_COPPER,
            offsetX = 0.125f, offsetY = 1.4375f, offsetZ = 0.125f,
            scaleX = 0.75f, scaleY = 0.75f, scaleZ = 0.75f
        )
    )

    private fun createBlockDisplay(
        id: UUID,
        baseLocation: Location,
        blockType: BlockType,
        offsetX: Float, offsetY: Float, offsetZ: Float,
        scaleX: Float, scaleY: Float, scaleZ: Float
    ): Entity {
        val blockData = blockType.createBlockData()
        val spawnLocation = baseLocation.clone()

        val blockDisplay = baseLocation.world.spawnEntity(spawnLocation, EntityType.BLOCK_DISPLAY) as BlockDisplay
        blockDisplay.block = blockData

        val transformation = Transformation(
            Vector3f(offsetX, offsetY, offsetZ), AxisAngle4f(),
            Vector3f(scaleX, scaleY, scaleZ), AxisAngle4f()
        )
        blockDisplay.transformation = transformation
        blockDisplay.customName(Component.text(id.toString()))
        return blockDisplay
    }

    fun remove(id: UUID, world: World, excluding: List<Entity> = emptyList()) {
        for (entity in world.entities) {
            if (excluding.contains(entity)) continue
            if (entity !is BlockDisplay) continue
            val customName = entity.customName() ?: continue
            if (customName is TextComponent && customName.content() == id.toString()) {
                entity.remove()
            }
        }
    }
}
