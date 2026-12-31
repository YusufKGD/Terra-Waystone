package com.terramonic.waystones.gui

import com.terramonic.waystones.data.PlayerWaystoneData
import com.terramonic.waystones.data.SavedWaystone
import com.terramonic.waystones.tileentity.AbstractWaystoneTileEntity
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.ItemType
import xyz.xenondevs.invui.dsl.item
import xyz.xenondevs.invui.dsl.itemProvider
import xyz.xenondevs.invui.dsl.scrollItemsGui
import xyz.xenondevs.invui.dsl.window
import xyz.xenondevs.invui.gui.Markers
import xyz.xenondevs.invui.item.Item
import xyz.xenondevs.nova.ui.overlay.guitexture.DefaultGuiTextures
import xyz.xenondevs.nova.ui.overlay.guitexture.getTitle
import xyz.xenondevs.nova.util.playClickSound
import xyz.xenondevs.nova.world.item.DefaultGuiItems
import xyz.xenondevs.nova.world.item.guiItemProvider

class SavedLocationsMenu(private val player: Player, private val waystone: AbstractWaystoneTileEntity) {

    private var pendingDelete: SavedWaystone? = null

    fun open() {
        val waystones = PlayerWaystoneData.getSavedWaystones(player)
        val items: List<Item> = waystones.take(waystone.maxPlayerWaystones.get()).map { w ->
            item {
                itemProvider by itemProvider(ItemType.ENDER_PEARL.createItemStack()) {
                    val maxRange = waystone.getMaxRange()
                    val destWorld = Bukkit.getWorld(w.worldName)
                    val location = destWorld?.let { Location(it, w.x + 0.5, w.y + 1.0, w.z + 0.5) }
                    val isDifferentWorld = destWorld != null && destWorld != player.world
                    val isInterdimensionalBlocked = isDifferentWorld && !waystone.enableInterdimensional.get()
                    val isTooFar = destWorld != null && !isDifferentWorld && player.location.distance(location!!) > maxRange

                    name by Component.text(w.name).color(if (isTooFar || isInterdimensionalBlocked) NamedTextColor.RED else NamedTextColor.AQUA)

                    val loreList = mutableListOf(
                        Component.translatable("terrawaystones.menu.saved_locations.world", Component.text(w.worldName)).color(NamedTextColor.GRAY),
                        Component.translatable("terrawaystones.menu.saved_locations.coords", Component.text(w.x.toString()), Component.text(w.y.toString()), Component.text(w.z.toString())).color(NamedTextColor.GRAY),
                        Component.text("")
                    )

                    if (isInterdimensionalBlocked) {
                        loreList.add(Component.translatable("terrawaystones.menu.saved_locations.different_world").color(NamedTextColor.RED))
                        loreList.add(Component.text(""))
                    } else if (isTooFar) {
                        loreList.add(Component.translatable("terrawaystones.menu.saved_locations.too_far").color(NamedTextColor.RED))
                        loreList.add(Component.text(""))
                    }

                    loreList.add(Component.translatable("terrawaystones.menu.saved_locations.left_click_select").color(NamedTextColor.YELLOW))
                    loreList.add(Component.translatable("terrawaystones.menu.saved_locations.right_click_rename").color(NamedTextColor.YELLOW))
                    loreList.add(Component.translatable("terrawaystones.menu.saved_locations.shift_left_click_delete").color(NamedTextColor.RED))

                    lore by loreList
                }
                onClick {
                    val isSameLocation = w.worldName == waystone.block.world.name && w.x == waystone.block.x && w.y == waystone.block.y && w.z == waystone.block.z

                    if (clickType.isRightClick && !clickType.isShiftClick) {
                        WaystoneRegistrationMenu(player, waystone).openRenameMenu(w)
                        return@onClick
                    }
                    if (clickType == ClickType.SHIFT_LEFT) {
                        pendingDelete = w
                        player.sendMessage(Component.translatable("terrawaystones.message.confirm_delete", Component.text(w.name)).color(NamedTextColor.YELLOW))
                        player.playSound(player.location, Sound.UI_BUTTON_CLICK, 1f, 1f)
                        return@onClick
                    }
                    if (clickType == ClickType.SHIFT_RIGHT) {
                        if (pendingDelete == w) {
                            PlayerWaystoneData.removeWaystone(player, w.worldName, w.x, w.y, w.z)
                            player.sendMessage(Component.translatable("terrawaystones.message.deleted", Component.text(w.name)).color(NamedTextColor.RED))
                            player.playSound(player.location, Sound.BLOCK_ANVIL_BREAK, 1f, 1f)
                            waystone.openMenu(player)
                        }
                        return@onClick
                    }
                    if (clickType.isLeftClick) {
                        if (isSameLocation) {
                            player.sendMessage(Component.translatable("terrawaystones.message.error.already_here").color(NamedTextColor.RED))
                            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
                            return@onClick
                        }

                        val maxRange = waystone.getMaxRange()
                        val destWorld = Bukkit.getWorld(w.worldName)
                        val location = destWorld?.let { Location(it, w.x + 0.5, w.y + 1.0, w.z + 0.5) }
                        val isDifferentWorld = destWorld != null && destWorld != player.world
                        val isInterdimensionalBlocked = isDifferentWorld && !waystone.enableInterdimensional.get()
                        val isTooFar = destWorld != null && !isDifferentWorld && player.location.distance(location!!) > maxRange

                        if (isInterdimensionalBlocked || isTooFar) {
                            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
                            return@onClick
                        }

                        PlayerWaystoneData.setSelectedDestination(player, w)
                        player.sendMessage(Component.translatable("terrawaystones.message.selected_destination", Component.text(w.name)).color(NamedTextColor.GREEN))
                        player.playSound(player.location, Sound.UI_BUTTON_CLICK, 1f, 1f)
                        waystone.openMenu(player)
                    }
                }
            }
        }

        val mainGui = scrollItemsGui(
            "1 - - - - - - - 2",
            "| x x x x x x x |",
            "| x x x x x x x |",
            "| x x x x x x x |",
            "| x x x x x x x |",
            "3 - - - b - - - 4"
        ) {
            content by items
            'x' by Markers.CONTENT_LIST_SLOT_HORIZONTAL
            'b' by item {
                itemProvider by DefaultGuiItems.ARROW_LEFT_ON.guiItemProvider
                onClick {
                    player.playClickSound()
                    waystone.openMenu(player)
                }
            }
        }

        val win = window(player) {
            title by DefaultGuiTextures.GENERIC_9x6.getTitle(Component.translatable("terrawaystones.menu.saved_locations.title"))
            upperGui by mainGui
        }
        waystone.menu.register(win)
        win.open()
    }
}
