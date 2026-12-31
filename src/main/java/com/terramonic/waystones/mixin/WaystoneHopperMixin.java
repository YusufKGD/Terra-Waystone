package com.terramonic.waystones.mixin;

import com.terramonic.waystones.compat.WaystoneHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HopperBlockEntity.class)
abstract class WaystoneHopperMixin {

    @Inject(
        method = "getBlockContainer(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/Container;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void getWaystoneBlockContainer(
        Level level,
        BlockPos pos,
        BlockState state,
        CallbackInfoReturnable<Container> cir
    ) {
        Container container = WaystoneHooks.getContainerForHopper(level, pos, state);
        if (container != null) {
            cir.setReturnValue(container);
        }
    }

}
