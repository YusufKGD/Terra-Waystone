package com.terramonic.waystones.registry

import com.terramonic.waystones.TerraWaystonesAddon
import com.terramonic.waystones.TerraWaystonesAddon.block
import com.terramonic.waystones.TerraWaystonesAddon.tileEntity
import com.terramonic.waystones.block.WaystoneBehavior
import com.terramonic.waystones.block.WaystoneTopBehavior
import com.terramonic.waystones.tileentity.EnergyWaystoneTileEntity
import com.terramonic.waystones.tileentity.WaystoneTileEntity
import org.bukkit.block.BlockType
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.registry.NovaBlockBuilder
import xyz.xenondevs.nova.registry.RegistryEntry
import xyz.xenondevs.nova.registry.entries.BlockTypeEntries
import xyz.xenondevs.nova.registry.entries.ItemTypeEntries
import xyz.xenondevs.nova.world.block.behavior.TileEntityDrops
import xyz.xenondevs.nova.world.block.sound.SoundGroup
import xyz.xenondevs.nova.world.item.tool.VanillaToolCategories
import xyz.xenondevs.nova.world.item.tool.VanillaToolTiers

@Init(stage = InitStage.PRE_PACK)
object Blocks {

    val WAYSTONE: RegistryEntry.Paper<BlockType> = tileEntity("waystone", ::WaystoneTileEntity) {
        stoneProperties()
        behaviors(WaystoneBehavior { WAYSTONE_TOP.get() }, TileEntityDrops)
        modelLess { BlockType.SMOOTH_STONE_SLAB.createBlockData() }
    }

    val WAYSTONE_TOP: RegistryEntry.Paper<BlockType> = block("waystone_top") {
        stoneProperties()
        behaviors(WaystoneTopBehavior { Items.WAYSTONE })
        modelLess { BlockType.LODESTONE.createBlockData() }
    }

    val ENERGY_WAYSTONE: RegistryEntry.Paper<BlockType>? = if (TerraWaystonesAddon.isMachinesInstalled) {
        tileEntity("energy_waystone", ::EnergyWaystoneTileEntity) {
            copperProperties()
            behaviors(WaystoneBehavior { ENERGY_WAYSTONE_TOP!!.get() }, TileEntityDrops)
            modelLess { BlockType.CUT_COPPER_SLAB.createBlockData() }
        }
    } else null

    val ENERGY_WAYSTONE_TOP: RegistryEntry.Paper<BlockType>? = if (TerraWaystonesAddon.isMachinesInstalled) {
        block("energy_waystone_top") {
            copperProperties()
            behaviors(WaystoneTopBehavior { Items.ENERGY_WAYSTONE!! })
            modelLess { BlockType.LODESTONE.createBlockData() }
        }
    } else null

    private fun NovaBlockBuilder.stoneProperties() {
        breakable(
            hardness = 3.0,
            toolCategories = setOf(VanillaToolCategories.PICKAXE),
            toolTier = VanillaToolTiers.WOOD,
            requiresToolForDrops = true,
            hitParticles = ItemTypeEntries.STONE,
            breakParticles = BlockTypeEntries.STONE
        )
        sounds(SoundGroup.STONE)
    }

    private fun NovaBlockBuilder.copperProperties() {
        breakable(
            hardness = 3.0,
            toolCategories = setOf(VanillaToolCategories.PICKAXE),
            toolTier = VanillaToolTiers.STONE,
            requiresToolForDrops = true,
            hitParticles = ItemTypeEntries.COPPER_BLOCK,
            breakParticles = BlockTypeEntries.COPPER_BLOCK
        )
        sounds(SoundGroup.COPPER)
    }

}
