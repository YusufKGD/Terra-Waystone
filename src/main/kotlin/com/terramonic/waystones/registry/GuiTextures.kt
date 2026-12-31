package com.terramonic.waystones.registry

import com.terramonic.waystones.TerraWaystonesAddon.guiTexture
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.resources.builder.layout.gui.GuiTextureAlignment

@Init(stage = InitStage.PRE_PACK)
object GuiTextures {

    val NAMING_WAYSTONE = guiTexture("naming_waystone") {
        texture {
            path("gui/naming_waystone")
            alignment(GuiTextureAlignment.TopLeft(GuiTextureAlignment.ANVIL_OFFSET, 0, -19))
        }
        inventoryLabel(false)
    }

    val WAYSTONE_SAVE_GUI = guiTexture("waystone_save_gui") {
        texture {
            path("gui/waystone_save_gui")
        }
        inventoryLabel(false)
    }

}
