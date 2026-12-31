package com.terramonic.waystones.tileentity

import com.terramonic.waystones.compat.WaystoneUpgradesFactory
import com.terramonic.waystones.data.SavedWaystone
import com.terramonic.waystones.registry.Blocks
import com.terramonic.waystones.util.WaystoneBlockDisplayModel
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.Player
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.invui.gui.SlotElementSupplier
import xyz.xenondevs.nova.config.entry
import xyz.xenondevs.nova.ui.menu.energyBar
import xyz.xenondevs.nova.world.block.NovaBlockState
import xyz.xenondevs.nova.world.block.config
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType.INSERT
import xyz.xenondevs.nova.world.item.DefaultGuiItems
import kotlin.math.max
import kotlin.math.roundToLong

class EnergyWaystoneTileEntity(
    block: Block,
    blockState: NovaBlockState,
    data: Compound
) : AbstractWaystoneTileEntity(block, blockState, data) {

    private val blockEntry = Blocks.ENERGY_WAYSTONE!!

    private val maxEnergy = blockEntry.config.entry<Long>(10000L, "capacity")
    val energyPerBlock = blockEntry.config.entry<Double>(1.0, "energy_per_block")
    val minEnergyCost = blockEntry.config.entry<Long>(1L, "min_energy_cost")
    val interdimensionalEnergyCost = blockEntry.config.entry<Long>(2000L, "interdimensional_energy_cost")

    override val teleportEnderPearlCost = blockEntry.config.entry<Int>(1, "teleport_ender_pearl_cost")
    override val maxDistance = blockEntry.config.entry<Int>(5000, "max_distance")
    override val cooldownSeconds = blockEntry.config.entry<Int>(10, "cooldown_seconds")
    override val enableInterdimensional = blockEntry.config.entry<Boolean>(true, "enable_interdimensional")
    override val maxRegistrations = blockEntry.config.entry<Int>(10, "max_registrations")
    override val maxPlayerWaystones = blockEntry.config.entry<Int>(28, "max_player_waystones")

    override val upgrades = WaystoneUpgradesFactory.create(this, includeEnergyUpgrade = true)
    private val energyHolder = upgrades.createEnergyHolder(
        this,
        maxEnergy,
        INSERT,
        WAYSTONE_BLOCKED_FACES
    )

    override fun createPowerBar(): SlotElementSupplier =
        energyBar(energyHolder, DefaultGuiItems.BAR_RED)

    override fun formatTeleportCostLore(player: Player, dest: SavedWaystone, pearlCost: Int): Component? {
        val destWorld = Bukkit.getWorld(dest.worldName) ?: return null
        val isDifferentWorld = destWorld != player.world
        val distance = if (!isDifferentWorld) {
            Location(destWorld, dest.x + 0.5, dest.y + 1.0, dest.z + 0.5).distance(player.location)
        } else null
        val cost = calculatePowerCost(distance, isDifferentWorld)
        return Component.translatable(
            "terrawaystones.menu.waystone.teleport_cost_energy",
            Component.text(cost).color(NamedTextColor.RED),
            Component.text(pearlCost).color(NamedTextColor.DARK_AQUA)
        ).color(NamedTextColor.GRAY)
    }

    override fun calculatePowerCost(distance: Double?, isInterdimensional: Boolean): Long {
        val baseCost = if (isInterdimensional || distance == null) {
            interdimensionalEnergyCost.get()
        } else {
            val raw = (distance * energyPerBlock.get()).roundToLong()
            max(minEnergyCost.get(), raw)
        }
        return max(1L, (baseCost * efficiencyMultiplier()).roundToLong())
    }

    override fun hasEnoughPower(cost: Long): Boolean = energyHolder.energy >= cost

    override fun consumePower(cost: Long) {
        energyHolder.energy -= cost
    }

    override fun sendNotEnoughPowerMessage(player: Player, cost: Long) {
        player.sendMessage(
            Component.translatable("terrawaystones.message.error.not_enough_energy", Component.text(cost))
                .color(NamedTextColor.RED)
        )
    }

    override fun spawnVisualModel() {
        WaystoneBlockDisplayModel.spawnEnergy(uuid, block.location)
    }

}
