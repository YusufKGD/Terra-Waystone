package com.terramonic.waystones.tileentity

import net.minecraft.core.Direction
import net.minecraft.world.Container
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack as NmsItemStack
import net.minecraft.world.item.Items as NmsItems
import org.bukkit.Location
import org.bukkit.craftbukkit.entity.CraftHumanEntity
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.entity.HumanEntity
import org.bukkit.inventory.InventoryHolder
import xyz.xenondevs.invui.inventory.event.UpdateReason

private val SLOTS = intArrayOf(0)

/**
 * NMS [WorldlyContainer] exposing a Waystone's Ender Pearl slot to vanilla Hoppers,
 * Hopper Minecarts, and Droppers. Accepts only Ender Pearls and prevents extraction from hoppers below.
 */
class WaystoneContainer(
    private val waystone: AbstractWaystoneTileEntity
) : WorldlyContainer {

    private var maxStack = Container.MAX_STACK

    override fun getContainerSize(): Int = 1

    override fun isEmpty(): Boolean = waystone.getPearlSlotItem()?.isEmpty != false

    override fun getItem(slot: Int): NmsItemStack {
        if (slot != 0) return NmsItemStack.EMPTY
        val bukkit = waystone.getPearlSlotItem() ?: return NmsItemStack.EMPTY
        if (bukkit.isEmpty) return NmsItemStack.EMPTY
        if (bukkit is CraftItemStack) {
            return CraftItemStack.unwrap(bukkit)
        }
        val craftStack = CraftItemStack.asBukkitCopy(CraftItemStack.asNMSCopy(bukkit))
        waystone.setPearlSlotItem(craftStack, UpdateReason.SUPPRESSED)
        val stored = waystone.getPearlSlotItem()
        return if (stored is CraftItemStack) CraftItemStack.unwrap(stored) else CraftItemStack.asNMSCopy(craftStack)
    }

    override fun removeItem(slot: Int, amount: Int): NmsItemStack {
        if (slot != 0 || amount <= 0) return NmsItemStack.EMPTY
        val live = getItem(0)
        if (live.isEmpty) return NmsItemStack.EMPTY

        val taken = live.split(amount)
        if (live.isEmpty) {
            waystone.setPearlSlotItem(null, UpdateReason.SUPPRESSED)
        }
        waystone.notifyPearlSlotWindows()
        return taken
    }

    override fun removeItemNoUpdate(slot: Int): NmsItemStack {
        if (slot != 0) return NmsItemStack.EMPTY
        val live = getItem(0)
        if (live.isEmpty) return NmsItemStack.EMPTY

        val result = live.copy()
        waystone.setPearlSlotItem(null, UpdateReason.SUPPRESSED)
        return result
    }

    override fun setItem(slot: Int, stack: NmsItemStack) {
        if (slot != 0) return
        if (!stack.isEmpty && !stack.`is`(NmsItems.ENDER_PEARL)) return
        val bukkit = if (stack.isEmpty) null else CraftItemStack.asBukkitCopy(stack)
        waystone.setPearlSlotItem(bukkit)
    }

    override fun canPlaceItem(slot: Int, stack: NmsItemStack): Boolean =
        slot == 0 && stack.`is`(NmsItems.ENDER_PEARL)

    override fun getSlotsForFace(side: Direction): IntArray = SLOTS

    override fun canPlaceItemThroughFace(index: Int, itemStack: NmsItemStack, direction: Direction?): Boolean =
        canPlaceItem(index, itemStack)

    override fun canTakeItemThroughFace(index: Int, stack: NmsItemStack, direction: Direction): Boolean =
        false

    override fun getMaxStackSize(): Int = maxStack

    override fun setMaxStackSize(size: Int) {
        maxStack = size
    }

    override fun setChanged() {
        waystone.notifyPearlSlotWindows()
    }

    override fun stillValid(player: Player): Boolean = waystone.isEnabled

    override fun clearContent() {
        waystone.setPearlSlotItem(null)
    }

    override fun getContents(): List<NmsItemStack> = listOf(getItem(0))

    override fun onOpen(who: CraftHumanEntity) = Unit

    override fun onClose(who: CraftHumanEntity) = Unit

    override fun getViewers(): List<HumanEntity> = emptyList()

    override fun getOwner(): InventoryHolder? = null

    override fun getLocation(): Location = waystone.block.location

}
