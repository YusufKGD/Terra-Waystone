package com.terramonic.waystones.tileentity

import com.terramonic.waystones.compat.WaystoneUpgradesFactory
import com.terramonic.waystones.data.SavedWaystone
import com.terramonic.waystones.registry.Blocks
import com.terramonic.waystones.util.WaystoneBlockDisplayModel
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.block.Block
import org.bukkit.entity.Player
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.commons.provider.combinedProvider
import xyz.xenondevs.invui.gui.SlotElementSupplier
import xyz.xenondevs.nova.config.entry
import xyz.xenondevs.nova.ui.menu.verticalBar
import xyz.xenondevs.nova.world.block.NovaBlockState
import xyz.xenondevs.nova.world.block.config
import xyz.xenondevs.nova.world.item.DefaultGuiItems
import kotlin.math.max
import kotlin.math.roundToInt

class WaystoneTileEntity(
    block: Block,
    blockState: NovaBlockState,
    data: Compound
) : AbstractWaystoneTileEntity(block, blockState, data) {

    val maxXp = Blocks.WAYSTONE.config.entry<Int>(2000, "max_xp")
    val xpPerBlock = Blocks.WAYSTONE.config.entry<Double>(0.1, "xp_per_block")
    val minXpCost = Blocks.WAYSTONE.config.entry<Int>(5, "min_xp_cost")
    val interdimensionalXpCost = Blocks.WAYSTONE.config.entry<Int>(150, "interdimensional_xp_cost")

    override val teleportEnderPearlCost = Blocks.WAYSTONE.config.entry<Int>(1, "teleport_ender_pearl_cost")
    override val maxDistance = Blocks.WAYSTONE.config.entry<Int>(5000, "max_distance")
    override val cooldownSeconds = Blocks.WAYSTONE.config.entry<Int>(10, "cooldown_seconds")
    override val enableInterdimensional = Blocks.WAYSTONE.config.entry<Boolean>(true, "enable_interdimensional")
    override val maxRegistrations = Blocks.WAYSTONE.config.entry<Int>(10, "max_registrations")
    override val maxPlayerWaystones = Blocks.WAYSTONE.config.entry<Int>(28, "max_player_waystones")

    // Persistent XP: preserved inside the dropped Waystone item when broken
    private val storedXpProvider = storedValue("xp", true) { 0 }
    var storedXp: Int by storedXpProvider

    override val upgrades = WaystoneUpgradesFactory.create(this, includeEnergyUpgrade = false)

    override fun createPowerBar(): SlotElementSupplier = verticalBar(
        percentage = combinedProvider(storedXpProvider, maxXp) { xp, cap ->
            if (cap <= 0) 0.0 else (xp.toDouble() / cap.toDouble()).coerceIn(0.0, 1.0)
        },
        barType = DefaultGuiItems.BAR_GREEN,
        modifyItemProvider = {
            name by Component.translatable("terrawaystones.menu.waystone.xp_bar.title", NamedTextColor.GREEN)
            lore by combinedProvider(storedXpProvider, maxXp) { xp, cap ->
                listOf(
                    Component.translatable(
                        "terrawaystones.menu.waystone.xp_bar.amount",
                        Component.text(xp).color(NamedTextColor.GREEN),
                        Component.text(cap).color(NamedTextColor.DARK_GREEN)
                    ).color(NamedTextColor.GRAY),
                    Component.empty(),
                    Component.translatable("terrawaystones.menu.waystone.xp_bar.deposit_level", NamedTextColor.YELLOW),
                    Component.translatable("terrawaystones.menu.waystone.xp_bar.deposit_all", NamedTextColor.YELLOW)
                )
            }
        },
        onClick = {
            if (clickType.isLeftClick) {
                handleXpDeposit(player, clickType.isShiftClick)
            }
        }
    )

    private fun handleXpDeposit(player: Player, depositAll: Boolean) {
        val cap = maxXp.get()
        val playerXp = player.calculateTotalExperiencePoints()
        val space = cap - storedXp
        if (playerXp <= 0 || space <= 0) {
            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 0.8f, 1f)
            return
        }

        val transfer = if (depositAll) {
            minOf(playerXp, space)
        } else {
            val currentLevelBase = totalXpForLevel(player.level)
            val targetLevel = if (playerXp > currentLevelBase) player.level else max(0, player.level - 1)
            val wanted = max(1, playerXp - totalXpForLevel(targetLevel))
            minOf(wanted, playerXp, space)
        }

        if (transfer > 0) {
            player.setExperienceLevelAndProgress(playerXp - transfer)
            storedXp += transfer
            player.playSound(player.location, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6f, if (depositAll) 1.25f else 1.05f)
        }
    }

    private fun totalXpForLevel(level: Int): Int = when {
        level <= 0 -> 0
        level <= 16 -> level * level + 6 * level
        level <= 31 -> (2.5 * level * level - 40.5 * level + 360.0).roundToInt()
        else -> (4.5 * level * level - 162.5 * level + 2220.0).roundToInt()
    }

    override fun formatTeleportCostLore(player: Player, dest: SavedWaystone, pearlCost: Int): Component? {
        val destWorld = Bukkit.getWorld(dest.worldName) ?: return null
        val isDifferentWorld = destWorld != player.world
        val distance = if (!isDifferentWorld) {
            Location(destWorld, dest.x + 0.5, dest.y + 1.0, dest.z + 0.5).distance(player.location)
        } else null
        val cost = calculatePowerCost(distance, isDifferentWorld)
        return Component.translatable(
            "terrawaystones.menu.waystone.teleport_cost_xp",
            Component.text(cost).color(NamedTextColor.GREEN),
            Component.text(pearlCost).color(NamedTextColor.DARK_AQUA)
        ).color(NamedTextColor.GRAY)
    }

    override fun calculatePowerCost(distance: Double?, isInterdimensional: Boolean): Long {
        val baseCost = if (isInterdimensional || distance == null) {
            interdimensionalXpCost.get()
        } else {
            val raw = (distance * xpPerBlock.get()).roundToInt()
            max(minXpCost.get(), raw)
        }
        return max(1, (baseCost * efficiencyMultiplier()).roundToInt()).toLong()
    }

    override fun hasEnoughPower(cost: Long): Boolean = storedXp >= cost

    override fun consumePower(cost: Long) {
        storedXp = max(0, storedXp - cost.toInt())
    }

    override fun sendNotEnoughPowerMessage(player: Player, cost: Long) {
        player.sendMessage(
            Component.translatable("terrawaystones.message.error.not_enough_xp", Component.text(cost))
                .color(NamedTextColor.RED)
        )
    }

    override fun spawnVisualModel() {
        WaystoneBlockDisplayModel.spawn(uuid, block.location)
    }

}
