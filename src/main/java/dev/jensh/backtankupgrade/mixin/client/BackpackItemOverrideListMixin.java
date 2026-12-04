package dev.jensh.backtankupgrade.mixin.client;

import dev.jensh.backtankupgrade.ModContent;
import dev.jensh.backtankupgrade.client.TankHolder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/** The backpack model is told what its tanks and battery look like right before each item is drawn; add ours to that. */
@Mixin(targets = "net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel$BackpackItemOverrideList", remap = false)
abstract class BackpackItemOverrideListMixin {
    @Shadow
    @Final
    private BackpackDynamicModel.BackpackBakedModel backpackModel;

    @Inject(method = "resolve", at = @At("RETURN"))
    private void backtankUpgrade$rememberTank(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed,
            CallbackInfoReturnable<BakedModel> callback) {
        ((TankHolder) (Object) backpackModel).backtankUpgrade$setTank(stack.get(ModContent.TANK.get()));
    }
}
