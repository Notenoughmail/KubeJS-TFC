package io.github.notenoughmail.kubejstfc.util.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.notenoughmail.kubejstfc.implementation.custom.block.KubeAnvilBlock;
import net.dries007.tfc.client.render.blockentity.AnvilBlockEntityRenderer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// TODO: TFC Next | Remove in favor of PR'd method
@Mixin(AnvilBlockEntityRenderer.class)
public class AnvilBlockEntityRendererMixin {

    @ModifyVariable(
            method = "render(Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("STORE"),
            name = "yOffset"
    )
    private float kubejs_tfc$CustomItemOffset(
            float yOffset,
            @Local(name = "state") BlockState state
    ) {
        return state.getBlock() instanceof KubeAnvilBlock kube ?
                kube.itemOffset() :
                yOffset;
    }
}
