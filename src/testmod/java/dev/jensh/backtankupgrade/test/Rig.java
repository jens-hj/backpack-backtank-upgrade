package dev.jensh.backtankupgrade.test;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import dev.jensh.backtankupgrade.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;

import java.util.UUID;

/** Shared building blocks for the game tests and the showcase. */
final class Rig {
    static ItemStack basic(int air) {
        return upgrade(ModContent.BACKTANK_UPGRADE.get(), air);
    }

    static ItemStack advanced(int air) {
        return upgrade(ModContent.ADVANCED_BACKTANK_UPGRADE.get(), air);
    }

    private static ItemStack upgrade(Item item, int air) {
        ItemStack stack = new ItemStack(item);
        if (air > 0) stack.set(AllDataComponents.BACKTANK_AIR, air);
        return stack;
    }

    /** A plain backpack with the given upgrades installed the way a player would: through its upgrade slots. */
    static ItemStack backpack(ItemStack... upgrades) {
        return backpack(ModItems.BACKPACK.get(), upgrades);
    }

    /** The same for a bigger backpack, which has room for more than one upgrade. */
    static ItemStack backpack(Item kind, ItemStack... upgrades) {
        ItemStack backpack = new ItemStack(kind);
        // A backpack only gets storage once it has been opened; give it one up front.
        BackpackWrapper.fromStack(backpack).setContentsUuid(UUID.randomUUID());
        IBackpackWrapper wrapper = BackpackWrapper.fromStack(backpack);
        for (int slot = 0; slot < upgrades.length; slot++) {
            ItemStack left = wrapper.getUpgradeHandler().insertItem(slot, upgrades[slot], false);
            if (!left.isEmpty()) throw new IllegalStateException("Upgrade slot " + slot + " refused " + upgrades[slot]);
        }
        return backpack;
    }

    static BackpackBlockEntity place(ServerLevel level, BlockPos pos, Direction facing, ItemStack backpack) {
        level.setBlock(pos, BuiltInRegistries.BLOCK.get(BuiltInRegistries.ITEM.getKey(backpack.getItem())).defaultBlockState().setValue(BackpackBlock.FACING, facing), 3);
        BackpackBlockEntity blockEntity = (BackpackBlockEntity) level.getBlockEntity(pos);
        blockEntity.setBackpack(backpack);
        blockEntity.refreshRenderState();
        return blockEntity;
    }

    /** A creative motor right above the backpack, turning its shaft down into the tank's input. */
    static void motorAbove(ServerLevel level, BlockPos backpack, int rpm) {
        BlockState motor = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", "creative_motor")).defaultBlockState()
            .setValue(CreativeMotorBlock.FACING, Direction.DOWN);
        level.setBlock(backpack.above(), motor, 3);
        if (level.getBlockEntity(backpack.above()) instanceof CreativeMotorBlockEntity entity) entity.generatedSpeed.setValue(rpm);
    }

    /** A motor two blocks up with a vertical shaft between it and the backpack. */
    static void shaftAbove(ServerLevel level, BlockPos backpack, int rpm) {
        BlockState shaft = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", "shaft")).defaultBlockState()
            .setValue(BlockStateProperties.AXIS, Direction.Axis.Y);
        level.setBlock(backpack.above(), shaft, 3);
        motorAbove(level, backpack.above(), rpm);
    }

    static int air(ItemStack stack) {
        return stack.getOrDefault(AllDataComponents.BACKTANK_AIR, 0);
    }

    private Rig() {
    }
}
