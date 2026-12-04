package dev.jensh.backtankupgrade.mixin;

import com.simibubi.create.content.equipment.armor.BacktankUtil;
import dev.jensh.backtankupgrade.BacktankTier;
import dev.jensh.backtankupgrade.ModContent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Create sizes every air source like its own backtank; a backpack's capacity comes from the installed upgrade instead. */
@Mixin(value = BacktankUtil.class, remap = false)
abstract class BacktankUtilMixin {
    @Inject(method = "maxAir(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private static void backtankUpgrade$backpackCapacity(ItemStack stack, CallbackInfoReturnable<Integer> callback) {
        BacktankTier tier = stack.get(ModContent.TANK.get());
        if (tier != null) callback.setReturnValue(tier.capacity());
    }
}
