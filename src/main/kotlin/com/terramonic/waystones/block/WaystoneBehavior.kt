package com.terramonic.waystones.block

import com.terramonic.waystones.data.PlayerWaystoneData
import com.terramonic.waystones.gui.WaystoneRegistrationMenu
import com.terramonic.waystones.registry.ContextParamTypes
import com.terramonic.waystones.tileentity.AbstractWaystoneTileEntity
import org.bukkit.block.Block
import org.bukkit.block.BlockType
import xyz.xenondevs.nova.context.Context
import xyz.xenondevs.nova.context.intention.BlockBreak
import xyz.xenondevs.nova.context.intention.BlockInteract
import xyz.xenondevs.nova.context.intention.BlockPlace
import xyz.xenondevs.nova.integration.protection.ProtectionManager
import xyz.xenondevs.nova.registry.tags.BlockTypeTags
import xyz.xenondevs.nova.util.BlockUtils
import xyz.xenondevs.nova.world.InteractionResult
import xyz.xenondevs.nova.world.block.NovaBlockState
import xyz.xenondevs.nova.world.block.behavior.BlockBehavior
import xyz.xenondevs.nova.world.block.blockType
import xyz.xenondevs.nova.world.block.novaBlockState
import xyz.xenondevs.nova.world.block.novaTileEntity

class WaystoneBehavior(
    private val topBlockType: () -> BlockType
) : BlockBehavior {

    override suspend fun canPlace(block: Block, data: NovaBlockState, ctx: Context<BlockPlace>): Boolean {
        val topBlock = block.getRelative(0, 1, 0)

        if (topBlock.blockType !in BlockTypeTags.REPLACEABLE || topBlock.novaBlockState != null)
            return false

        if (!ProtectionManager.canPlace(ctx))
            return false

        return true
    }

    override fun handlePlace(block: Block, state: NovaBlockState, ctx: Context<BlockPlace>) {
        val topBlock = block.getRelative(0, 1, 0)
        val sectionCtx = Context.intention(BlockPlace)
            .param(BlockPlace.BLOCK, topBlock)
            .param(BlockPlace.BLOCK_TYPE, topBlockType())
            .param(BlockPlace.BLOCK_PLACE_EFFECTS, false)
            .build()
        BlockUtils.placeBlock(sectionCtx)
    }

    override fun use(block: Block, state: NovaBlockState, ctx: Context<BlockInteract>): InteractionResult {
        return handleUse(block, ctx)
    }

    override fun handleBreak(block: Block, state: NovaBlockState, ctx: Context<BlockBreak>) {
        if (ctx[ContextParamTypes.WAYSTONE_RECURSIVE])
            return

        val topBlock = block.getRelative(0, 1, 0)
        val sectionCtx = Context.intention(BlockBreak)
            .param(BlockBreak.BLOCK, topBlock)
            .param(BlockBreak.SOURCE_ENTITY, ctx[BlockBreak.SOURCE_ENTITY])
            .param(BlockBreak.SOURCE_TILE_ENTITY, ctx[BlockBreak.SOURCE_TILE_ENTITY])
            .param(BlockBreak.SOURCE_LOCATION, ctx[BlockBreak.SOURCE_LOCATION])
            .param(BlockBreak.TOOL_ITEM_STACK, ctx[BlockBreak.TOOL_ITEM_STACK])
            .param(BlockBreak.HELD_ITEM_STACK, ctx[BlockBreak.HELD_ITEM_STACK])
            .param(BlockBreak.BLOCK_DROPS, ctx[BlockBreak.BLOCK_DROPS])
            .param(BlockBreak.BLOCK_STORAGE_DROPS, ctx[BlockBreak.BLOCK_STORAGE_DROPS])
            .param(BlockBreak.BLOCK_BREAK_EFFECTS, ctx[BlockBreak.BLOCK_BREAK_EFFECTS])
            .param(ContextParamTypes.WAYSTONE_RECURSIVE, true)
            .build()
        BlockUtils.breakBlockNaturally(sectionCtx)
    }

    override fun handleNeighborChanged(block: Block, state: NovaBlockState) {
        (block.novaTileEntity as? AbstractWaystoneTileEntity)?.updateNeighborNetworkConnections()
    }

    companion object {
        fun handleUse(block: Block, ctx: Context<BlockInteract>): InteractionResult {
            val player = ctx[BlockInteract.SOURCE_PLAYER] ?: return InteractionResult.Pass
            if (player.isSneaking) return InteractionResult.Pass
            val te = block.novaTileEntity as? AbstractWaystoneTileEntity ?: return InteractionResult.Pass

            val savedWaystones = PlayerWaystoneData.getSavedWaystones(player)
            val isSaved = savedWaystones.any {
                it.worldName == block.world.name && it.x == block.x && it.y == block.y && it.z == block.z
            }

            if (isSaved) {
                te.openMenu(player)
            } else {
                WaystoneRegistrationMenu(player, te).open()
            }
            return InteractionResult.Success(swing = true)
        }
    }

}
