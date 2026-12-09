package com.example.hvnner.mixin;

import com.example.hvnner.HvnnerCounter;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class BreakMixin {
    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void hvnner$broke(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) HvnnerCounter.incrementBroken();
    }
}
