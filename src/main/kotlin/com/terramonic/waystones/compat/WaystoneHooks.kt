package com.terramonic.waystones.compat

import com.terramonic.waystones.tileentity.AbstractWaystoneTileEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.Container
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import xyz.xenondevs.nova.world.block.novaTileEntity

/**
 * Static bridge called from Origami mixins in `net.minecraft.*`.
 */
object WaystoneHooks {

    @JvmStatic
    fun getContainerForHopper(level: Level, pos: BlockPos, state: BlockState?): Container? {
        if (state == null) return null
        val id = BuiltInRegistries.BLOCK.getKey(state.block)
        if (id.namespace != "terrawaystones") return null

        val basePos = when (id.path) {
            "waystone", "energy_waystone" -> pos
            "waystone_top", "energy_waystone_top" -> pos.below()
            else -> return null
        }

        val te = level.world.getBlockAt(basePos.x, basePos.y, basePos.z).novaTileEntity as? AbstractWaystoneTileEntity
            ?: return null
        return te.nmsContainer
    }

}
