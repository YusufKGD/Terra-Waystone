package com.terramonic.waystones.tileentity

import com.terramonic.waystones.TerraWaystonesAddon
import com.terramonic.waystones.compat.WaystoneUpgrades
import com.terramonic.waystones.data.PlayerWaystoneData
import com.terramonic.waystones.data.SavedWaystone
import com.terramonic.waystones.gui.SavedLocationsMenu
import com.terramonic.waystones.registry.Items
import com.terramonic.waystones.util.WaystoneBlockDisplayModel
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.minecraft.core.BlockPos
import net.minecraft.world.Container
import net.minecraft.world.WorldlyContainer
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.craftbukkit.CraftWorld
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.scheduler.BukkitTask
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.commons.provider.Provider
import xyz.xenondevs.invui.dsl.gui
import xyz.xenondevs.invui.dsl.item
import xyz.xenondevs.invui.dsl.itemProvider
import xyz.xenondevs.invui.gui.SlotElement
import xyz.xenondevs.invui.gui.SlotElementSupplier
import xyz.xenondevs.invui.inventory.event.ItemPreUpdateEvent
import xyz.xenondevs.invui.inventory.event.UpdateReason
import xyz.xenondevs.invui.item.ItemBuilder
import xyz.xenondevs.nova.context.Context
import xyz.xenondevs.nova.context.intention.BlockBreak
import xyz.xenondevs.nova.context.intention.BlockPlace
import xyz.xenondevs.nova.ui.menu.sideconfig.openSideConfigItem
import xyz.xenondevs.nova.util.CubeFaceMap
import xyz.xenondevs.nova.util.CubeFaceSet
import xyz.xenondevs.nova.world.block.NovaBlockState
import xyz.xenondevs.nova.world.block.blockType
import xyz.xenondevs.nova.world.block.isNova
import xyz.xenondevs.nova.world.block.tileentity.NetworkedTileEntity
import xyz.xenondevs.nova.world.block.tileentity.TileEntityMenu
import xyz.xenondevs.nova.world.block.tileentity.network.NetworkManager
import xyz.xenondevs.nova.world.block.tileentity.network.type.DefaultNetworkTypes
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType.INSERT
import xyz.xenondevs.nova.world.chunkPos
import xyz.xenondevs.nova.world.item.DefaultGuiItems
import xyz.xenondevs.nova.world.item.createItemStack
import xyz.xenondevs.nova.world.item.guiItemProvider
import xyz.xenondevs.nova.world.item.itemType
import kotlin.math.max

internal val WAYSTONE_BLOCKED_FACES = CubeFaceSet(up = true)
internal val WAYSTONE_ALLOWED_FACES = listOf(
    BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST, BlockFace.DOWN
)

abstract class AbstractWaystoneTileEntity(
    block: Block,
    blockState: NovaBlockState,
    data: Compound
) : NetworkedTileEntity(block, blockState, data) {

    abstract val teleportEnderPearlCost: Provider<Int>
    abstract val maxDistance: Provider<Int>
    abstract val cooldownSeconds: Provider<Int>
    abstract val enableInterdimensional: Provider<Boolean>
    abstract val maxRegistrations: Provider<Int>
    abstract val maxPlayerWaystones: Provider<Int>

    protected abstract val upgrades: WaystoneUpgrades

    // Persistent inventory: keeps stored Ender Pearls inside the dropped Waystone item when broken
    protected val inventory = storedInventory(
        "inventory",
        1,
        persistent = true,
        preUpdateHandler = ::handlePearlPreUpdate
    )
    protected val itemHolder = storedItemHolder(
        inventory to INSERT,
        blockedFaces = WAYSTONE_BLOCKED_FACES
    )

    val nmsContainer: WorldlyContainer = WaystoneContainer(this)

    var activeTeleportTask: BukkitTask? = null

    protected abstract fun createPowerBar(): SlotElementSupplier
    protected abstract fun formatTeleportCostLore(player: Player, dest: SavedWaystone, pearlCost: Int): Component?
    protected abstract fun calculatePowerCost(distance: Double?, isInterdimensional: Boolean): Long
    protected abstract fun hasEnoughPower(cost: Long): Boolean
    protected abstract fun consumePower(cost: Long)
    protected abstract fun sendNotEnoughPowerMessage(player: Player, cost: Long)
    protected abstract fun spawnVisualModel()

    private fun handlePearlPreUpdate(event: ItemPreUpdateEvent) {
        if (!event.isRemove) {
            val newItem = event.newItem
            if (newItem != null && newItem.itemType != ItemType.ENDER_PEARL) {
                event.isCancelled = true
            }
        }
    }

    override fun requestsLocalNetwork(face: BlockFace): Boolean = false

    override fun handlePlace(ctx: Context<BlockPlace>) {
        super.handlePlace(ctx)
        var config = itemHolder.connectionConfig
        for (face in WAYSTONE_ALLOWED_FACES) {
            config = config.with(face, desiredConnectionType(face))
        }
        itemHolder.connectionConfig = config
    }

    override val menu = TileEntityMenu.window {
        val viewer = this.viewer

        val pearlGhostProvider = ItemBuilder(Items.UI_ENDER_PEARL_GHOST.createItemStack())
            .setName(Component.translatable("terrawaystones.menu.waystone.pearl_slot", NamedTextColor.AQUA))
            .addLoreLines(Component.translatable("terrawaystones.menu.waystone.pearl_slot_lore", NamedTextColor.GRAY))

        val upgradesButton = upgrades.createOpenUpgradesButton(this)

        upperGui by gui(
            "1 - - - - - - - 2",
            "| s # # # # # e |",
            if (upgradesButton != null) "| u # p w c # e |" else "| # # p w c # e |",
            "| # # # # # # e |",
            "3 - - - - - - - 4"
        ) {
            's' by openSideConfigItem(
                inventories = mapOf(itemHolder.getNetworkedInventory(inventory) to "inventory.terrawaystones.storage"),
                itemProvider = DefaultGuiItems.SIDE_CONFIG_BTN.guiItemProvider
            )
            'e' by createPowerBar()
            if (upgradesButton != null) {
                'u' by upgradesButton
            }
            'p' by SlotElement.InventoryLink(inventory, 0, pearlGhostProvider)
            'w' by item {
                itemProvider by itemProvider(ItemType.COMPASS.createItemStack()) {
                    name by Component.translatable("terrawaystones.menu.saved_locations.title")
                }
                onClick {
                    SavedLocationsMenu(player, this@AbstractWaystoneTileEntity).open()
                }
            }
            'c' by item {
                itemProvider by itemProvider(ItemType.ENDER_EYE.createItemStack()) {
                    val dest = PlayerWaystoneData.getSelectedDestination(viewer)
                    name by Component.translatable("terrawaystones.menu.waystone.teleport")
                    if (dest != null) {
                        val pearlCost = teleportEnderPearlCost.get()
                        val loreLines = mutableListOf<Component>(
                            Component.translatable(
                                "terrawaystones.menu.waystone.teleport_selected",
                                Component.text(dest.name).color(NamedTextColor.AQUA)
                            ).color(NamedTextColor.GRAY)
                        )
                        formatTeleportCostLore(viewer, dest, pearlCost)?.let { loreLines += it }
                        lore by loreLines
                    } else {
                        lore by listOf(Component.translatable("terrawaystones.menu.waystone.teleport_unselected", NamedTextColor.GRAY))
                    }
                }
                onClick {
                    handleTeleportClick(player)
                }
            }
        }
    }

    private fun handleTeleportClick(player: Player) {
        val dest = PlayerWaystoneData.getSelectedDestination(player)
        if (dest == null) {
            player.sendMessage(Component.translatable("terrawaystones.message.error.no_destination").color(NamedTextColor.RED))
            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
            return
        }

        if (dest.worldName == block.world.name && dest.x == block.x && dest.y == block.y && dest.z == block.z) {
            player.sendMessage(Component.translatable("terrawaystones.message.error.already_here").color(NamedTextColor.RED))
            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
            return
        }

        val destWorld = Bukkit.getWorld(dest.worldName)
        if (destWorld == null) {
            player.sendMessage(Component.translatable("terrawaystones.message.error.world_not_found").color(NamedTextColor.RED))
            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
            return
        }

        val isDifferentWorld = destWorld != player.world
        if (isDifferentWorld && !enableInterdimensional.get()) {
            player.sendMessage(Component.translatable("terrawaystones.message.error.interdimensional_disabled").color(NamedTextColor.RED))
            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
            return
        }

        val baseLoc = Location(destWorld, dest.x + 0.5, dest.y + 1.0, dest.z + 0.5)
        val distance: Double? = if (!isDifferentWorld) {
            val dist = baseLoc.distance(player.location)
            if (dist > getMaxRange()) {
                player.sendMessage(Component.translatable("terrawaystones.message.error.too_far").color(NamedTextColor.RED))
                player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
                return
            }
            dist
        } else null

        val powerCost = calculatePowerCost(distance, isDifferentWorld)
        val pearlCost = teleportEnderPearlCost.get()

        val pearlStack = inventory.getUnsafeItem(0)
        if (pearlStack == null || pearlStack.itemType != ItemType.ENDER_PEARL || pearlStack.amount < pearlCost) {
            player.sendMessage(Component.translatable("terrawaystones.message.error.not_enough_pearls", Component.text(pearlCost)).color(NamedTextColor.RED))
            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
            return
        }

        if (!hasEnoughPower(powerCost)) {
            sendNotEnoughPowerMessage(player, powerCost)
            player.playSound(player.location, Sound.ENTITY_VILLAGER_NO, 1f, 1f)
            return
        }

        player.closeInventory()
        val delay = getTeleportDelay()
        player.sendMessage(Component.translatable("terrawaystones.message.teleporting", Component.text(delay)).color(NamedTextColor.YELLOW))

        val startLoc = player.location.clone()
        val darknessDurationTicks = (delay * 20) + 20
        player.addPotionEffect(PotionEffect(PotionEffectType.DARKNESS, darknessDurationTicks, 0))

        activeTeleportTask = object : BukkitRunnable() {
            var ticksLeft = delay * 20

            override fun run() {
                if (!player.isOnline || player.isDead || !isEnabled) {
                    if (player.isOnline) {
                        player.removePotionEffect(PotionEffectType.DARKNESS)
                    }
                    activeTeleportTask = null
                    cancel()
                    return
                }

                if (player.world != startLoc.world || player.location.distanceSquared(startLoc) > 0.5) {
                    player.sendMessage(Component.translatable("terrawaystones.message.error.moved").color(NamedTextColor.RED))
                    player.removePotionEffect(PotionEffectType.DARKNESS)
                    activeTeleportTask = null
                    cancel()
                    return
                }

                if (ticksLeft % 20 == 0 && ticksLeft > 0) {
                    player.playSound(player.location, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f)
                    player.world.spawnParticle(Particle.PORTAL, player.location.clone().add(0.0, 1.0, 0.0), 50, 0.5, 1.0, 0.5, 0.1)
                }

                if (ticksLeft <= 0) {
                    val pStack = inventory.getUnsafeItem(0)
                    if (pStack == null || pStack.itemType != ItemType.ENDER_PEARL || pStack.amount < pearlCost) {
                        player.sendMessage(Component.translatable("terrawaystones.message.error.not_enough_pearls", Component.text(pearlCost)).color(NamedTextColor.RED))
                        player.removePotionEffect(PotionEffectType.DARKNESS)
                        activeTeleportTask = null
                        cancel()
                        return
                    }
                    if (!hasEnoughPower(powerCost)) {
                        sendNotEnoughPowerMessage(player, powerCost)
                        player.removePotionEffect(PotionEffectType.DARKNESS)
                        activeTeleportTask = null
                        cancel()
                        return
                    }

                    val safeLocation = getSafeLocation(baseLoc)
                    if (safeLocation == null) {
                        player.sendMessage(Component.translatable("terrawaystones.message.error.no_safe_location").color(NamedTextColor.RED))
                        player.removePotionEffect(PotionEffectType.DARKNESS)
                        activeTeleportTask = null
                        cancel()
                        return
                    }

                    inventory.addItemAmount(SELF_UPDATE_REASON, 0, -pearlCost)
                    consumePower(powerCost)

                    player.teleport(safeLocation)
                    player.playSound(player.location, Sound.BLOCK_PORTAL_TRIGGER, 1f, 0.5f)
                    player.removePotionEffect(PotionEffectType.DARKNESS)
                    player.sendMessage(Component.translatable("terrawaystones.message.teleported", Component.text(dest.name)).color(NamedTextColor.GREEN))
                    PlayerWaystoneData.setSelectedDestination(player, null)
                    activeTeleportTask = null
                    cancel()
                    return
                }
                ticksLeft -= 5
            }
        }.runTaskTimer(TerraWaystonesAddon.plugin!!, 0L, 5L)
    }

    fun openMenu(player: Player) {
        if (activeTeleportTask != null) {
            player.sendMessage(Component.translatable("terrawaystones.message.error.locked").color(NamedTextColor.RED))
            return
        }
        val selected = PlayerWaystoneData.getSelectedDestination(player)
        if (selected != null && selected.worldName == block.world.name && selected.x == block.x && selected.y == block.y && selected.z == block.z) {
            PlayerWaystoneData.setSelectedDestination(player, null)
        }
        menu.open(player)
    }

    fun getMaxRange(): Double {
        val base = maxDistance.get().toDouble()
        return base + upgrades.getRangeBonus()
    }

    fun getTeleportDelay(): Int {
        return max(0, cooldownSeconds.get() - upgrades.getSpeedReduction())
    }

    protected fun efficiencyMultiplier(): Double {
        return (1.0 - upgrades.getEfficiencyReduction()).coerceIn(0.1, 1.0)
    }

    fun getPearlSlotItem(): ItemStack? = inventory.getUnsafeItem(0)

    fun setPearlSlotItem(item: ItemStack?, reason: UpdateReason? = SELF_UPDATE_REASON) {
        inventory.setItem(reason, 0, item)
    }

    fun notifyPearlSlotWindows() {
        inventory.notifyWindows(0)
    }

    fun updateNeighborNetworkConnections() {
        if (!isEnabled) return

        val desired = HashMap<BlockFace, NetworkConnectionType>(WAYSTONE_ALLOWED_FACES.size)
        for (face in WAYSTONE_ALLOWED_FACES) {
            desired[face] = desiredConnectionType(face)
        }

        NetworkManager.queueWrite(block.chunkPos) { state ->
            if (this !in state) return@queueWrite

            val itemNetworkType = DefaultNetworkTypes.ITEM.get()
            var current: CubeFaceMap<NetworkConnectionType> = itemHolder.connectionConfig
            for ((face, targetType) in desired) {
                if (current[face] != targetType) {
                    current = current.with(face, targetType)
                    itemHolder.connectionConfig = current
                    state.handleEndPointAllowedFacesChange(this, itemNetworkType, face)
                }
            }
        }
    }

    private fun desiredConnectionType(face: BlockFace): NetworkConnectionType {
        val neighbor = block.getRelative(face)
        if (!neighbor.blockType.isNova) {
            val level = (block.world as CraftWorld).handle
            val neighborPos = BlockPos(neighbor.x, neighbor.y, neighbor.z)
            if (level.getBlockEntity(neighborPos) is Container) {
                return NetworkConnectionType.NONE
            }
        }
        return INSERT
    }

    private fun getSafeLocation(baseLoc: Location): Location? {
        val world = baseLoc.world
        val cx = baseLoc.blockX
        val cy = baseLoc.blockY
        val cz = baseLoc.blockZ

        val yOffsets = listOf(-1, 0, 1, -2, 2)

        for (yOffset in yOffsets) {
            val y = cy + yOffset
            for (radius in 0..3) {
                for (x in cx - radius..cx + radius) {
                    for (z in cz - radius..cz + radius) {
                        if (x == cx && z == cz && (y == cy || y == cy + 1)) continue

                        val blockUnder = world.getBlockAt(x, y - 1, z)
                        val b = world.getBlockAt(x, y, z)
                        val blockAbove = world.getBlockAt(x, y + 1, z)

                        if (blockUnder.isSolid && b.isEmpty && blockAbove.isEmpty) {
                            return Location(world, x + 0.5, y.toDouble(), z + 0.5, baseLoc.yaw, baseLoc.pitch)
                        }
                    }
                }
            }
        }
        return null
    }

    override fun handleEnable() {
        super.handleEnable()
        WaystoneBlockDisplayModel.remove(uuid, block.world)
        spawnVisualModel()
        updateNeighborNetworkConnections()
    }

    override fun handleBreak(ctx: Context<BlockBreak>) {
        super.handleBreak(ctx)
        block.world.playSound(block.location, Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1f, 0.5f)
        PlayerWaystoneData.removeWaystoneFromAllOnline(block.world.name, block.x, block.y, block.z)
    }

    override fun handleDisable() {
        super.handleDisable()
        activeTeleportTask?.cancel()
        activeTeleportTask = null
        WaystoneBlockDisplayModel.remove(uuid, block.world)
    }

}
