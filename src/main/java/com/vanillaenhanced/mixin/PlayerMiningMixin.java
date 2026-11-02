package com.vanillaenhanced.mixin;

import com.vanillaenhanced.ModItems;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMiningMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void vanillaenhanced$underwater(BlockState state, CallbackInfoReturnable<Float> cir) {
        Player player = (Player)(Object)this;
        // Eye submersion is the same condition vanilla uses for underwater mining.
        if (player.isEyeInFluid(FluidTags.WATER) && ModItems.isCopperTool(player.getMainHandItem().getItem()))
            cir.setReturnValue(cir.getReturnValue() * 1.5f);
    }
}
