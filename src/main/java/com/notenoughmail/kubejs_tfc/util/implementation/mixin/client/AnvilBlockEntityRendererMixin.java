package com.notenoughmail.kubejs_tfc.util.implementation.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.notenoughmail.kubejs_tfc.block.AnvilBlockBuilder;
import net.dries007.tfc.client.render.blockentity.AnvilBlockEntityRenderer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = AnvilBlockEntityRenderer.class, remap = false)
public class AnvilBlockEntityRendererMixin {

    @ModifyVariable(
            method = "lambda$render$0",
            at = @At("STORE"),
            name = "yOffset"
    )
    private static float kubejs_tfc$CustomItemOffset(float yOffset, @Local(name = "state") BlockState state) {
        return state.getBlock() instanceof AnvilBlockBuilder.AnvilBlockJS js ?
                js.getItemOffset() :
                yOffset;
    }
}
