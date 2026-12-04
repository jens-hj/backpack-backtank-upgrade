package dev.jensh.backtankupgrade.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.jensh.backtankupgrade.BacktankTier;
import dev.jensh.backtankupgrade.BacktankUpgradeWrapper;
import dev.jensh.backtankupgrade.ModContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/** The moving parts of a placed backpack's tank: the shaft input poking out of the top, and the cogs on the tank. */
public final class TankRenderer {
    private static final Map<BackpackBlockEntity, Optional<BacktankTier>> MESHED = new WeakHashMap<>();

    public static void render(BackpackBlockEntity backpack, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = backpack.getLevel();
        if (level == null) return;
        BlockPos pos = backpack.getBlockPos();
        BlockState state = backpack.getBlockState();
        BacktankTier tier = backpack.getBackpackWrapper().getBackpack().get(ModContent.TANK.get());

        // The tank body is baked into the chunk; installing or removing the upgrade does not otherwise rebuild it.
        Optional<BacktankTier> current = Optional.ofNullable(tier);
        Optional<BacktankTier> meshed = MESHED.put(backpack, current);
        if (meshed != null && !meshed.equals(current)) level.sendBlockUpdated(pos, state, state, 8);
        if (tier == null || !(state.getBlock() instanceof BackpackBlock)) return;

        float speed = BacktankUpgradeWrapper.inputSpeed(level, pos);
        float shaftAngle = 0;
        if (speed != 0 && level.getBlockEntity(pos.above()) instanceof KineticBlockEntity kinetic) {
            shaftAngle = KineticBlockEntityRenderer.getAngleForBe(kinetic, pos.above(), Direction.Axis.Y);
        }
        double time = level.getGameTime() % 28800 + partialTick;
        float cogAngle = (float) (speed / 4 * time % 360);

        VertexConsumer consumer = buffers.getBuffer(Sheets.cutoutBlockSheet());
        ModelBlockRenderer renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();

        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose(Axis.YP.rotation(shaftAngle));
        pose.translate(-.5, 0, -.5);
        renderer.renderModel(pose.last(), consumer, null, TankModels.model(tier, TankModels.Part.SHAFT), 1, 1, 1, light, overlay, ModelData.EMPTY, null);
        pose.popPose();

        pose.pushPose();
        pose.mulPose(TankModels.facing(state.getValue(BackpackBlock.FACING)));
        pose.mulPose(TankModels.placement(state.getValue(BackpackBlock.BATTERY)));
        // Same axle as on Create's backtank.
        pose.translate(0, 6.5 / 16, 11 / 16.0);
        pose.mulPose(Axis.XP.rotationDegrees(cogAngle));
        pose.translate(0, -6.5 / 16, -11 / 16.0);
        renderer.renderModel(pose.last(), consumer, null, TankModels.model(tier, TankModels.Part.COGS), 1, 1, 1, light, overlay, ModelData.EMPTY, null);
        pose.popPose();
    }

    private TankRenderer() {
    }
}
