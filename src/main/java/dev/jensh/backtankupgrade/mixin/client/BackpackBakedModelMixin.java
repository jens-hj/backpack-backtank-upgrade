package dev.jensh.backtankupgrade.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.jensh.backtankupgrade.BacktankTier;
import dev.jensh.backtankupgrade.ModContent;
import dev.jensh.backtankupgrade.client.TankHolder;
import dev.jensh.backtankupgrade.client.TankModels;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds the tank to the backpack's own model, so it shows wherever the backpack does: placed, worn, held, dropped and
 * in inventories. It takes the place of the front pouch, like the battery does.
 */
@Mixin(targets = "net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel$BackpackBakedModel", remap = false)
abstract class BackpackBakedModelMixin implements TankHolder {
    @Shadow
    private boolean battery;
    @Unique
    @Nullable
    private BacktankTier backtankUpgrade$tank;

    @Override
    public void backtankUpgrade$setTank(@Nullable BacktankTier tier) {
        backtankUpgrade$tank = tier;
    }

    /** Items carry the tank on the model (set just before drawing); blocks get it per position through model data. */
    @Unique
    @Nullable
    private BacktankTier backtankUpgrade$tankOf(@Nullable BlockState state, ModelData data) {
        return state == null ? backtankUpgrade$tank : data.get(TankModels.TANK);
    }

    @ModifyReturnValue(method = "getQuads", at = @At("RETURN"))
    private List<BakedQuad> backtankUpgrade$addTank(List<BakedQuad> quads, @Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType renderType) {
        if (side != null || renderType == RenderType.translucent()) return quads;
        BacktankTier tier = backtankUpgrade$tankOf(state, data);
        if (tier == null) return quads;
        List<BakedQuad> withTank = new ArrayList<>(quads);
        withTank.addAll(state == null
            ? TankModels.itemQuads(tier, battery)
            : TankModels.blockQuads(tier, state.getValue(BackpackBlock.BATTERY), state.getValue(BackpackBlock.FACING)));
        return withTank;
    }

    @WrapWithCondition(method = "getQuads", at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedbackpacks/client/render/BackpackDynamicModel$BackpackBakedModel;addFront(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/neoforged/neoforge/client/model/data/ModelData;Ljava/util/List;ZLnet/minecraft/client/renderer/RenderType;)V"))
    private boolean backtankUpgrade$tankReplacesFrontPouch(@Coerce Object model, @Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, List<BakedQuad> quads, boolean hasBattery, @Nullable RenderType renderType) {
        return hasBattery || backtankUpgrade$tankOf(state, data) == null;
    }

    @ModifyReturnValue(method = "getModelData", at = @At("RETURN"))
    private ModelData backtankUpgrade$tankData(ModelData data, BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData original) {
        if (level.getBlockEntity(pos) instanceof BackpackBlockEntity backpack) {
            BacktankTier tier = backpack.getBackpackWrapper().getBackpack().get(ModContent.TANK.get());
            if (tier != null) return data.derive().with(TankModels.TANK, tier).build();
        }
        return data;
    }
}
