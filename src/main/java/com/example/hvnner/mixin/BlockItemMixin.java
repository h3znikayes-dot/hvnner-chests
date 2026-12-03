package com.example.hvnner.mixin;

import com.example.hvnner.HvnnerCounter;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

@Mixin(BlockItem.class)
public class BlockItemMixin {
    @Unique
    private boolean hvnner$matches;

    // Read the name before placing, because the last item in a stack is used up.
    @Inject(method = "place", at = @At("HEAD"))
    private void hvnner$before(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        // Client side and our own player only, so singleplayer doesn't count twice.
        if (!context.getLevel().isClientSide() || context.getPlayer() != Minecraft.getInstance().player) return;
        hvnner$matches = context.getItemInHand().getHoverName().getString()
                .toLowerCase(Locale.ROOT).contains("hvnner");
    }

    @Inject(method = "place", at = @At("RETURN"))
    private void hvnner$after(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!context.getLevel().isClientSide() || context.getPlayer() != Minecraft.getInstance().player) return;
        if (hvnner$matches && cir.getReturnValue().consumesAction()) HvnnerCounter.increment();
        hvnner$matches = false;
    }
}
