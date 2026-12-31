package com.terramonic.waystones.compat

import xyz.xenondevs.commons.provider.Provider
import xyz.xenondevs.invui.dsl.WindowDsl
import xyz.xenondevs.invui.item.Item
import xyz.xenondevs.nova.addon.simpleupgrades.openUpgradesItem
import xyz.xenondevs.nova.addon.simpleupgrades.registry.UpgradeTypes
import xyz.xenondevs.nova.addon.simpleupgrades.storedEnergyHolder
import xyz.xenondevs.nova.addon.simpleupgrades.storedUpgradeHolder
import xyz.xenondevs.nova.util.CubeFaceSet
import xyz.xenondevs.nova.world.block.tileentity.NetworkedTileEntity
import xyz.xenondevs.nova.world.block.tileentity.TileEntity
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType
import xyz.xenondevs.nova.world.block.tileentity.network.type.energy.holder.DefaultEnergyHolder

/**
 * Isolated `Simple_Upgrades` bridge — only loaded by the JVM when `Simple_Upgrades` is present.
 */
internal class SimpleUpgradesBridge(
    tileEntity: TileEntity,
    includeEnergyUpgrade: Boolean
) : WaystoneUpgrades {

    private val upgradeHolder = if (includeEnergyUpgrade) {
        tileEntity.storedUpgradeHolder(
            UpgradeTypes.SPEED,
            UpgradeTypes.EFFICIENCY,
            UpgradeTypes.ENERGY,
            UpgradeTypes.RANGE
        )
    } else {
        tileEntity.storedUpgradeHolder(
            UpgradeTypes.SPEED,
            UpgradeTypes.EFFICIENCY,
            UpgradeTypes.RANGE
        )
    }

    override fun getRangeBonus(): Double = upgradeHolder.getValue(UpgradeTypes.RANGE).toDouble()

    override fun getSpeedReduction(): Int = upgradeHolder.getValue(UpgradeTypes.SPEED).toInt()

    override fun getEfficiencyReduction(): Double = upgradeHolder.getValue(UpgradeTypes.EFFICIENCY)

    override fun createOpenUpgradesButton(windowDsl: WindowDsl): Item =
        with(windowDsl) { openUpgradesItem(upgradeHolder) }

    override fun createEnergyHolder(
        tileEntity: NetworkedTileEntity,
        maxEnergy: Provider<Long>,
        allowedConnectionType: NetworkConnectionType,
        blockedFaces: CubeFaceSet
    ): DefaultEnergyHolder = tileEntity.storedEnergyHolder(maxEnergy, upgradeHolder, allowedConnectionType, blockedFaces)

}
