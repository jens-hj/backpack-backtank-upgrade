package dev.jensh.backtankupgrade.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import dev.jensh.backtankupgrade.BackpackAir;
import dev.jensh.backtankupgrade.BacktankTier;
import dev.jensh.backtankupgrade.ModContent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create sizes every air source like its own backtank, and draws an air tool's charge bar by asking the source item for
 * its own bar. A backpack's capacity comes from the installed upgrade, and a backpack item has no bar of its own.
 */
@Mixin(value = BacktankUtil.class, remap = false)
abstract class BacktankUtilMixin {
    private static final String BAR_WIDTH = "Lnet/minecraft/world/item/Item;getBarWidth(Lnet/minecraft/world/item/ItemStack;)I";
    private static final String BAR_COLOR = "Lnet/minecraft/world/item/Item;getBarColor(Lnet/minecraft/world/item/ItemStack;)I";

    @Inject(method = "maxAir(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private static void backtankUpgrade$backpackCapacity(ItemStack stack, CallbackInfoReturnable<Integer> callback) {
        BacktankTier tier = stack.get(ModContent.TANK.get());
        if (tier != null) callback.setReturnValue(tier.capacity());
    }

    @WrapOperation(method = "getBarWidth", at = @At(value = "INVOKE", target = BAR_WIDTH))
    private static int backtankUpgrade$barWidth(Item item, ItemStack source, Operation<Integer> original) {
        return source.has(ModContent.TANK) ? BackpackAir.barWidth(source) : original.call(item, source);
    }

    /** The same question, asked from the lambda Create uses when several air sources are worn at once. */
    @WrapOperation(method = "lambda$getBarWidth$*", at = @At(value = "INVOKE", target = BAR_WIDTH), require = 0)
    private static int backtankUpgrade$barWidthOfSeveral(Item item, ItemStack source, Operation<Integer> original) {
        return source.has(ModContent.TANK) ? BackpackAir.barWidth(source) : original.call(item, source);
    }

    @WrapOperation(method = "getBarColor", at = @At(value = "INVOKE", target = BAR_COLOR))
    private static int backtankUpgrade$barColor(Item item, ItemStack source, Operation<Integer> original) {
        return source.has(ModContent.TANK) ? BacktankItem.BAR_COLOR : original.call(item, source);
    }
}
