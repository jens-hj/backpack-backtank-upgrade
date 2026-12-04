package dev.jensh.backtankupgrade.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jensh.backtankupgrade.client.TankRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BackpackBlockEntityRenderer.class, remap = false)
abstract class BackpackBlockEntityRendererMixin {
    @Inject(method = "render(Lnet/p3pp3rf1y/sophisticatedbackpacks/backpack/BackpackBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
        at = @At("TAIL"))
    private void backtankUpgrade$renderTank(BackpackBlockEntity backpack, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay,
            CallbackInfo callback) {
        TankRenderer.render(backpack, partialTick, pose, buffers, light, overlay);
    }
}
