package dev.jensh.backtankupgrade;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.particle.AirParticleData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/**
 * While installed, the air lives on the backpack item itself (Create's backtank_air component) so that both sides see it
 * without opening the backpack. It moves over from the upgrade when installed and back onto it when taken out.
 */
public class BacktankUpgradeWrapper extends UpgradeWrapperBase<BacktankUpgradeWrapper, BacktankUpgradeItem> implements ITickableUpgrade {
    private int chargeDelay;

    public BacktankUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
    }

    @Override
    public boolean hideSettingsTab() {
        return true;
    }

    @Override
    public boolean canBeDisabled() {
        return false;
    }

    @Nullable
    private ItemStack backpack() {
        return storageWrapper instanceof IBackpackWrapper wrapper && !wrapper.getBackpack().isEmpty() ? wrapper.getBackpack() : null;
    }

    @Override
    public void onAdded() {
        ItemStack backpack = backpack();
        if (backpack == null) return;
        BacktankTier tier = upgradeItem.tier();
        backpack.set(ModContent.TANK, tier);
        backpack.set(AllDataComponents.BACKTANK_AIR, Math.min(tier.capacity(), upgrade.getOrDefault(AllDataComponents.BACKTANK_AIR, 0)));
    }

    @Override
    public void onBeforeRemoved() {
        ItemStack backpack = backpack();
        if (backpack == null || !backpack.has(ModContent.TANK)) return;
        // The stack leaving the slot is this very instance, so it carries the air out with it.
        int air = backpack.getOrDefault(AllDataComponents.BACKTANK_AIR, 0);
        if (air > 0) upgrade.set(AllDataComponents.BACKTANK_AIR, air);
        else upgrade.remove(AllDataComponents.BACKTANK_AIR);
        backpack.remove(ModContent.TANK);
        backpack.remove(AllDataComponents.BACKTANK_AIR);
    }

    @Override
    public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
        ItemStack backpack = backpack();
        if (backpack == null) return;
        if (backpack.get(ModContent.TANK.get()) != upgradeItem.tier()) backpack.set(ModContent.TANK, upgradeItem.tier());
        // Like a backtank, it only fills while standing as a block under a turning shaft.
        if (entity == null && level instanceof ServerLevel serverLevel) charge(serverLevel, pos, backpack);
    }

    private void charge(ServerLevel level, BlockPos pos, ItemStack backpack) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BackpackBlock) || state.getValue(BlockStateProperties.WATERLOGGED)) return;
        float speed = Math.abs(inputSpeed(level, pos));
        if (speed == 0) return;
        if (chargeDelay > 0) {
            chargeDelay--;
            return;
        }
        int max = upgradeItem.tier().capacity();
        int air = backpack.getOrDefault(AllDataComponents.BACKTANK_AIR, 0);
        if (air >= max) return;

        // Same pace as Create's backtank: faster shafts add more air, more often.
        int filled = Math.min(max, air + Mth.clamp(((int) speed - 100) / 20, 1, 5));
        backpack.set(AllDataComponents.BACKTANK_AIR, filled);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) blockEntity.setChanged();
        chargeDelay = Mth.clamp((int) (128f - speed / 5f) - 108, 0, 20);

        Vec3 center = Vec3.atCenterOf(pos);
        if (filled < max) {
            Vec3 from = center.add((level.random.nextDouble() - 0.5) * 1.3, (level.random.nextDouble() - 0.5) * 1.3, (level.random.nextDouble() - 0.5) * 1.3);
            Vec3 motion = center.subtract(from);
            level.sendParticles(new AirParticleData(1, .05f), from.x, from.y, from.z, 0, motion.x, motion.y, motion.z, 1);
        } else {
            AllSoundEvents.CONFIRM.playOnServer(level, pos, 0.4f, 1);
            for (int degrees = 0; degrees < 360; degrees += 10) {
                Vec3 motion = new Vec3(.25, 0.1, 0).yRot(degrees * Mth.DEG_TO_RAD);
                Vec3 from = center.add(motion.normalize().scale(.25));
                level.sendParticles(ParticleTypes.SPIT, from.x, from.y, from.z, 0, motion.x, motion.y, motion.z, 1);
            }
        }
    }

    /** Rotation arriving from above, where the tank's shaft input sticks out of the backpack. */
    public static float inputSpeed(Level level, BlockPos backpackPos) {
        BlockPos above = backpackPos.above();
        BlockState state = level.getBlockState(above);
        if (state.getBlock() instanceof IRotate rotating && rotating.hasShaftTowards(level, above, state, Direction.DOWN)
            && level.getBlockEntity(above) instanceof KineticBlockEntity kinetic) return kinetic.getSpeed();
        return 0;
    }
}
