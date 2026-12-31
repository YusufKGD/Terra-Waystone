package com.terramonic.waystones.registry

import com.terramonic.waystones.TerraWaystonesAddon
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.registry.registryEntrySetOf
import xyz.xenondevs.nova.ui.waila.DefaultWailaInfoProviders
import xyz.xenondevs.nova.ui.waila.WailaIcon
import xyz.xenondevs.nova.world.block.NovaBlockState

@Init(stage = InitStage.PRE_PACK)
object WailaInfoProviders {

    init {
        TerraWaystonesAddon.wailaInfoProvider<NovaBlockState>("waystone_top") {
            blocks = registryEntrySetOf(Blocks.WAYSTONE_TOP)
            infoProvider { player, block, _ ->
                val baseBlock = block.getRelative(0, -1, 0)
                DefaultWailaInfoProviders.DEFAULT.get().getInfo(player, baseBlock, baseBlock.blockData)
            }
        }
        TerraWaystonesAddon.wailaIconProvider<NovaBlockState>("waystone") {
            blocks = registryEntrySetOf(Blocks.WAYSTONE, Blocks.WAYSTONE_TOP)
            iconProvider {
                WailaIcon.Item(Items.WAYSTONE.get())
            }
        }

        val energyBase = Blocks.ENERGY_WAYSTONE
        val energyTop = Blocks.ENERGY_WAYSTONE_TOP
        val energyItem = Items.ENERGY_WAYSTONE
        if (energyBase != null && energyTop != null && energyItem != null) {
            TerraWaystonesAddon.wailaInfoProvider<NovaBlockState>("energy_waystone_top") {
                blocks = registryEntrySetOf(energyTop)
                infoProvider { player, block, _ ->
                    val baseBlock = block.getRelative(0, -1, 0)
                    DefaultWailaInfoProviders.DEFAULT.get().getInfo(player, baseBlock, baseBlock.blockData)
                }
            }
            TerraWaystonesAddon.wailaIconProvider<NovaBlockState>("energy_waystone") {
                blocks = registryEntrySetOf(energyBase, energyTop)
                iconProvider {
                    WailaIcon.Item(energyItem.get())
                }
            }
        }
    }

}
