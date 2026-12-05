package dev.jensh.backtankupgrade.test;

import com.simibubi.create.content.equipment.armor.BacktankUtil;
import dev.jensh.backtankupgrade.BacktankTier;
import dev.jensh.backtankupgrade.BacktankUpgradeItem;
import dev.jensh.backtankupgrade.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;

@GameTestHolder("backtank_upgrade")
@PrefixGameTestTemplate(false)
public final class BacktankTests {
    private static final BlockPos SPOT = new BlockPos(7, 1, 7);

    private static ItemStack placed(GameTestHelper test) {
        return ((BackpackBlockEntity) test.getBlockEntity(SPOT)).getBackpackWrapper().getBackpack();
    }

    /** A motor straight on top fills the tank to exactly one backtank's worth. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void fillsFromMotorAbove(GameTestHelper test) {
        Rig.place(test.getLevel(), test.absolutePos(SPOT), Direction.NORTH, Rig.backpack(Rig.basic(0)));
        Rig.motorAbove(test.getLevel(), test.absolutePos(SPOT), 256);
        test.succeedWhen(() -> {
            int air = Rig.air(placed(test));
            test.assertTrue(air == BacktankUtil.maxAirWithoutEnchants(), "air is " + air);
        });
    }

    /** A vertical shaft works the same, and the advanced tank fills to twice a backtank. */
    @GameTest(template = "empty", timeoutTicks = 600)
    public static void advancedFillsFromShaftAbove(GameTestHelper test) {
        Rig.place(test.getLevel(), test.absolutePos(SPOT), Direction.EAST, Rig.backpack(Rig.advanced(0)));
        Rig.shaftAbove(test.getLevel(), test.absolutePos(SPOT), 256);
        test.succeedWhen(() -> {
            int air = Rig.air(placed(test));
            test.assertTrue(air == 2 * BacktankUtil.maxAirWithoutEnchants(), "air is " + air);
        });
    }

    @GameTest(template = "empty")
    public static void staysEmptyWithoutRotation(GameTestHelper test) {
        Rig.place(test.getLevel(), test.absolutePos(SPOT), Direction.NORTH, Rig.backpack(Rig.basic(0)));
        Rig.motorAbove(test.getLevel(), test.absolutePos(SPOT), 0);
        test.runAfterDelay(60, () -> {
            test.assertTrue(Rig.air(placed(test)) == 0, "filled without rotation: " + Rig.air(placed(test)));
            test.succeed();
        });
    }

    /** A sideways shaft above has no end pointing at the tank, so it must not charge it. */
    @GameTest(template = "empty")
    public static void ignoresShaftThatDoesNotPointDown(GameTestHelper test) {
        Rig.place(test.getLevel(), test.absolutePos(SPOT), Direction.NORTH, Rig.backpack(Rig.basic(0)));
        Rig.motorAbove(test.getLevel(), test.absolutePos(SPOT), 256);
        test.setBlock(SPOT.above(), test.getBlockState(SPOT.above()).setValue(com.simibubi.create.content.kinetics.motor.CreativeMotorBlock.FACING, Direction.EAST));
        if (test.getBlockEntity(SPOT.above()) instanceof com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity motor) motor.generatedSpeed.setValue(256);
        test.runAfterDelay(60, () -> {
            test.assertTrue(Rig.air(placed(test)) == 0, "filled from a sideways shaft: " + Rig.air(placed(test)));
            test.succeed();
        });
    }

    /** Worn on the chest, Create finds the backpack as an air source and drains it. */
    @GameTest(template = "empty")
    public static void wornBackpackSuppliesAir(GameTestHelper test) {
        ItemStack backpack = Rig.backpack(Rig.basic(500));
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        test.assertTrue(BacktankUtil.getAllWithAir(player).isEmpty(), "air source before wearing");
        player.setItemSlot(EquipmentSlot.CHEST, backpack);
        test.assertTrue(BacktankUtil.getAllWithAir(player).contains(backpack), "worn backpack is not an air source");
        test.assertTrue(BacktankUtil.maxAir(backpack) == BacktankUtil.maxAirWithoutEnchants(), "capacity " + BacktankUtil.maxAir(backpack));
        BacktankUtil.consumeAir(player, backpack, 100);
        test.assertTrue(Rig.air(backpack) == 400, "air after use " + Rig.air(backpack));
        test.succeed();
    }

    /** In the hotbar it is only cargo. */
    @GameTest(template = "empty")
    public static void carriedBackpackSuppliesNothing(GameTestHelper test) {
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(0, Rig.backpack(Rig.basic(500)));
        test.assertTrue(BacktankUtil.getAllWithAir(player).isEmpty(), "carried backpack supplied air");
        test.succeed();
    }

    /** Air above one backtank's worth survives being used: Create must see the advanced capacity, not its own. */
    @GameTest(template = "empty")
    public static void advancedKeepsAirAboveOneBacktank(GameTestHelper test) {
        int backtank = BacktankUtil.maxAirWithoutEnchants();
        ItemStack backpack = Rig.backpack(Rig.advanced(backtank + 500));
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.CHEST, backpack);
        test.assertTrue(BacktankUtil.maxAir(backpack) == BacktankTier.ADVANCED.capacity(), "capacity " + BacktankUtil.maxAir(backpack));
        BacktankUtil.consumeAir(player, backpack, 1);
        test.assertTrue(Rig.air(backpack) == backtank + 499, "air after use " + Rig.air(backpack));
        test.succeed();
    }

    /** Taking the upgrade out takes the air with it and leaves a plain backpack. */
    @GameTest(template = "empty")
    public static void removingUpgradeTakesAirAlong(GameTestHelper test) {
        ItemStack backpack = Rig.backpack(Rig.basic(321));
        test.assertTrue(backpack.get(ModContent.TANK.get()) == BacktankTier.BASIC && Rig.air(backpack) == 321, "air did not move onto the backpack");
        ItemStack upgrade = BackpackWrapper.fromStack(backpack).getUpgradeHandler().extractItem(0, 1, false);
        test.assertTrue(upgrade.getItem() instanceof BacktankUpgradeItem && Rig.air(upgrade) == 321, "upgrade came out with " + Rig.air(upgrade));
        test.assertTrue(!backpack.has(ModContent.TANK) && Rig.air(backpack) == 0, "backpack kept its tank");
        test.succeed();
    }

    /** Air tools draw their charge from the worn backpack's own bar, so it has to track the air. */
    @GameTest(template = "empty")
    public static void chargeBarFollowsAir(GameTestHelper test) {
        int backtank = BacktankUtil.maxAirWithoutEnchants();
        test.assertTrue(dev.jensh.backtankupgrade.BackpackAir.barWidth(Rig.backpack(Rig.basic(backtank))) == 13, "full basic tank is not a full bar");
        test.assertTrue(dev.jensh.backtankupgrade.BackpackAir.barWidth(Rig.backpack(Rig.advanced(backtank))) == 7, "half full advanced tank is not half a bar");
        test.assertTrue(dev.jensh.backtankupgrade.BackpackAir.barWidth(Rig.backpack(Rig.basic(0))) == 0, "empty tank shows a bar");
        test.assertTrue(dev.jensh.backtankupgrade.BackpackAir.barWidth(new ItemStack(net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems.BACKPACK.get())) == 0, "plain backpack shows a bar");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void onlyOneBacktankPerBackpack(GameTestHelper test) {
        ItemStack backpack = Rig.backpack(Rig.basic(0));
        IBackpackWrapper wrapper = BackpackWrapper.fromStack(backpack);
        ItemStack second = Rig.advanced(0);
        test.assertFalse(((BacktankUpgradeItem) second.getItem()).canAddUpgradeTo(wrapper, second, true, false).successful(), "second backtank accepted");
        test.succeed();
    }
}
