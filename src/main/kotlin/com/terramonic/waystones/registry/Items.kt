package com.terramonic.waystones.registry

import com.terramonic.waystones.TerraWaystonesAddon.item
import org.bukkit.inventory.ItemType
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.registry.RegistryEntry

@Init(stage = InitStage.PRE_PACK)
object Items {

    val WAYSTONE: RegistryEntry.Paper<ItemType> = item(Blocks.WAYSTONE) {
        modelDefinition {
            model = buildModel { getModel("terrawaystones:item/waystone") }
        }
    }

    val ENERGY_WAYSTONE: RegistryEntry.Paper<ItemType>? = Blocks.ENERGY_WAYSTONE?.let { block ->
        item(block) {
            modelDefinition {
                model = buildModel { getModel("terrawaystones:item/energy_waystone") }
            }
        }
    }

    val UI_YES = item("ui_yes") {
        hidden(true)
        modelDefinition {
            model = buildModel { getModel("terrawaystones:item/yes") }
        }
    }

    val UI_NO = item("ui_no") {
        hidden(true)
        modelDefinition {
            model = buildModel { getModel("terrawaystones:item/no") }
        }
    }

    val UI_ENDER_PEARL_GHOST = item("ui_ender_pearl_ghost") {
        hidden(true)
        modelDefinition {
            model = buildModel { getModel("terrawaystones:item/ender_pearl_ghost") }
        }
    }

}
