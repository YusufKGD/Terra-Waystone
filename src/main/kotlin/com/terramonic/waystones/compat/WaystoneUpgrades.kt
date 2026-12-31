package com.terramonic.waystones.compat

import xyz.xenondevs.commons.provider.Provider
import xyz.xenondevs.invui.dsl.WindowDsl
import xyz.xenondevs.invui.item.Item
import xyz.xenondevs.nova.util.CubeFaceSet
import xyz.xenondevs.nova.world.block.tileentity.NetworkedTileEntity
import xyz.xenondevs.nova.world.block.tileentity.TileEntity
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType
import xyz.xenondevs.nova.world.block.tileentity.network.type.energy.holder.DefaultEnergyHolder

/**
 * Abstraction over optional `Simple_Upgrades` integration so Waystone tile entities
 * never load any `Simple_Upgrades` classes unless the addon is installed.
 */
interface WaystoneUpgrades {
    fun getRangeBonus(): Double
    fun getSpeedReduction(): Int
    fun getEfficiencyReduction(): Double
    fun createOpenUpgradesButton(windowDsl: WindowDsl): Item?
    fun createEnergyHolder(
        tileEntity: NetworkedTileEntity,
        maxEnergy: Provider<Long>,
        allowedConnectionType: NetworkConnectionType,
        blockedFaces: CubeFaceSet
    ): DefaultEnergyHolder
}

object NoOpWaystoneUpgrades : WaystoneUpgrades {
    override fun getRangeBonus(): Double = 0.0
    override fun getSpeedReduction(): Int = 0
    override fun getEfficiencyReduction(): Double = 0.0
    override fun createOpenUpgradesButton(windowDsl: WindowDsl): Item? = null
    override fun createEnergyHolder(
        tileEntity: NetworkedTileEntity,
        maxEnergy: Provider<Long>,
        allowedConnectionType: NetworkConnectionType,
        blockedFaces: CubeFaceSet
    ): DefaultEnergyHolder = tileEntity.storedEnergyHolder(maxEnergy, allowedConnectionType, blockedFaces)
}

object WaystoneUpgradesFactory {
    fun create(tileEntity: TileEntity, includeEnergyUpgrade: Boolean): WaystoneUpgrades {
        return if (com.terramonic.waystones.TerraWaystonesAddon.isSimpleUpgradesInstalled) {
            SimpleUpgradesBridge(tileEntity, includeEnergyUpgrade)
        } else {
            NoOpWaystoneUpgrades
        }
    }
}
