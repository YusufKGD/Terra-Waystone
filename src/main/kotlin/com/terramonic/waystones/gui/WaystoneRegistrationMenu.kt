package com.terramonic.waystones.gui

import com.terramonic.waystones.data.PlayerWaystoneData
import com.terramonic.waystones.data.SavedWaystone
import com.terramonic.waystones.data.WaystoneManager
import com.terramonic.waystones.registry.GuiTextures
import com.terramonic.waystones.registry.Items
import com.terramonic.waystones.tileentity.AbstractWaystoneTileEntity
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Sound
import org.bukkit.entity.Player
import xyz.xenondevs.invui.dsl.anvilWindow
import xyz.xenondevs.invui.dsl.gui
import xyz.xenondevs.invui.dsl.item
import xyz.xenondevs.invui.dsl.itemProvider
import xyz.xenondevs.invui.dsl.window
import xyz.xenondevs.nova.ui.overlay.guitexture.getTitle
import xyz.xenondevs.nova.world.item.createItemStack

class WaystoneRegistrationMenu(private val player: Player, private val waystone: AbstractWaystoneTileEntity) {

    fun open() {
        val win = window(player) {
            title by GuiTextures.WAYSTONE_SAVE_GUI.getTitle(Component.translatable("terrawaystones.menu.registration.title"))
            upperGui by gui(
                "1 - - - - - - - 2",
                "| # # N # Y # # |",
                "3 - - - - - - - 4"
            ) {
                'Y' by item {
                    itemProvider by itemProvider(Items.UI_YES.createItemStack()) {
                        name by Component.translatable("terrawaystones.menu.registration.yes")
                        lore by listOf(Component.translatable("terrawaystones.menu.registration.yes_lore"))
                    }
                    onClick {
                        player.playSound(player.location, Sound.UI_BUTTON_CLICK, 1f, 1f)
                        player.closeInventory()
                        openAnvil(player)
                    }
                }
                'N' by item {
                    itemProvider by itemProvider(Items.UI_NO.createItemStack()) {
                        name by Component.translatable("terrawaystones.menu.registration.no")
                        lore by listOf(Component.translatable("terrawaystones.menu.registration.no_lore"))
                    }
                    onClick {
                        player.playSound(player.location, Sound.UI_BUTTON_CLICK, 1f, 1f)
                        player.closeInventory()
                    }
                }
            }
        }
        waystone.menu.register(win)
        win.open()
    }

    private fun openAnvil(p: Player) {
        val playerWaystones = PlayerWaystoneData.getSavedWaystones(p)
        if (playerWaystones.size >= waystone.maxPlayerWaystones.get()) {
            p.sendMessage(Component.translatable("terrawaystones.message.max_player_waystones").color(NamedTextColor.RED))
            return
        }

        val currentRegistrations = WaystoneManager.getRegistrations(waystone.block.location)
        if (currentRegistrations >= waystone.maxRegistrations.get()) {
            p.sendMessage(Component.translatable("terrawaystones.message.max_registrations").color(NamedTextColor.RED))
            return
        }

        val win = anvilWindow(p) {
            title by GuiTextures.NAMING_WAYSTONE.getTitle(Component.translatable("terrawaystones.menu.naming.title"))
            upperGui by gui(". . o") {
                'o' by item {
                    itemProvider by itemProvider(Items.UI_YES.createItemStack()) {
                        name by Component.translatable("terrawaystones.menu.naming.confirm")
                    }
                    onClick {
                        val nameStr = text.get()
                        if (nameStr.isNotBlank()) {
                            val w = SavedWaystone(nameStr, waystone.block.world.name, waystone.block.x, waystone.block.y, waystone.block.z)
                            PlayerWaystoneData.addWaystone(p, w)
                            WaystoneManager.incrementRegistration(waystone.block.location)
                            p.sendMessage(Component.translatable("terrawaystones.message.waystone_saved", Component.text(nameStr)))
                            p.playSound(p.location, Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, 1f, 1f)
                            player.closeInventory()
                            // After saving, open the actual menu
                            waystone.openMenu(p)
                        }
                    }
                }
            }
        }
        waystone.menu.register(win)
        win.open()
    }

    fun openRenameMenu(w: SavedWaystone) {
        val win = anvilWindow(player) {
            title by GuiTextures.NAMING_WAYSTONE.getTitle(Component.translatable("terrawaystones.menu.naming.title"))
            upperGui by gui(". . o") {
                'o' by item {
                    itemProvider by itemProvider(Items.UI_YES.createItemStack()) {
                        name by Component.translatable("terrawaystones.menu.naming.confirm")
                    }
                    onClick {
                        val nameStr = text.get()
                        if (nameStr.isNotBlank()) {
                            val list = PlayerWaystoneData.getSavedWaystones(player)
                            val index = list.indexOfFirst { it.worldName == w.worldName && it.x == w.x && it.y == w.y && it.z == w.z }
                            if (index != -1) {
                                list[index].name = nameStr
                                PlayerWaystoneData.saveWaystones(player, list)
                                // Also update selected destination if it's the renamed one
                                val selected = PlayerWaystoneData.getSelectedDestination(player)
                                if (selected != null && selected.worldName == w.worldName && selected.x == w.x && selected.y == w.y && selected.z == w.z) {
                                    selected.name = nameStr
                                    PlayerWaystoneData.setSelectedDestination(player, selected)
                                }
                            }
                            player.sendMessage(Component.translatable("terrawaystones.message.waystone_saved", Component.text(nameStr)))
                            player.closeInventory()
                            waystone.openMenu(player)
                        }
                    }
                }
            }
        }
        waystone.menu.register(win)
        win.open()
    }
}
