package dev.jensh.backtankupgrade.test;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Rotations;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Builds a few backpacks with backtanks in a fresh flat world and photographs them: placed and charging under shafts,
 * worn on armour stands, and as items. Enabled with -Dbacktankupgrade.showcase=<output dir>; run through scripts/headless.py.
 */
public final class Showcase {
    private final Path out = Path.of(System.getProperty("backtankupgrade.showcase"));
    private final Deque<Step> steps = new ArrayDeque<>();
    private final List<String> report = new ArrayList<>();
    private boolean started, planned, done;
    private int ticks, wait, ground;

    private interface Step {
        boolean run(Minecraft mc, MinecraftServer server) throws Exception;
    }

    public static void register() {
        Showcase showcase = new Showcase();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> showcase.tick());
    }

    private void tick() {
        if (done) return;
        Minecraft mc = Minecraft.getInstance();
        try {
            if (++ticks > 20 * 60 * 10) throw new IllegalStateException("Showcase timed out");
            if (!started) {
                if (!(mc.screen instanceof TitleScreen)) return;
                started = true;
                mc.createWorldOpenFlows().createFreshLevel("showcase",
                    new LevelSettings("Showcase", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                    new WorldOptions(20261204L, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    new TitleScreen());
                return;
            }
            MinecraftServer server = mc.getSingleplayerServer();
            if (mc.level == null || mc.player == null || server == null) return;
            if (!planned) {
                planned = true;
                plan();
            }
            if (wait > 0) {
                wait--;
                return;
            }
            while (!steps.isEmpty() && steps.peek().run(mc, server)) {
                steps.poll();
                if (wait > 0) return;
            }
            if (steps.isEmpty()) finish(mc, "ok\n" + String.join("\n", report));
        } catch (Throwable error) {
            error.printStackTrace();
            finish(mc, error + "\n" + String.join("\n", report));
        }
    }

    private void finish(Minecraft mc, String message) {
        done = true;
        try {
            Files.createDirectories(out);
            Files.writeString(out.resolve("result.txt"), message);
        } catch (Exception ignored) {
        }
        mc.stop();
    }

    /** With Accessories installed the run is only a check that a backpack in its back slot supplies air on both sides. */
    private void planAccessories() {
        pause(40);
        steps.add(onServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            ItemStack backpack = Rig.backpack(Rig.basic(dev.jensh.backtankupgrade.BacktankTier.BASIC.capacity() / 3));
            try {
                Class<?> capability = Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
                Object worn = capability.getMethod("get", net.minecraft.world.entity.LivingEntity.class).invoke(null, player);
                java.util.Map<?, ?> containers = (java.util.Map<?, ?>) capability.getMethod("getContainers").invoke(worn);
                report.add("accessory slots=" + containers.keySet());
                Object back = containers.get("back");
                net.minecraft.world.Container slots = (net.minecraft.world.Container) back.getClass().getMethod("getAccessories").invoke(back);
                slots.setItem(0, backpack);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException(error);
            }
        }));
        pause(40);
        steps.add(onServer(server -> report.add("server " + describe(server.getPlayerList().getPlayers().get(0)))));
        steps.add((mc, server) -> {
            report.add("client " + describe(mc.player));
            ItemStack tool = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", "potato_cannon")));
            int width = com.simibubi.create.content.equipment.armor.BacktankUtil.getBarWidth(tool, 200);
            report.add("tool bar width=" + width);
            if (width != 4) throw new IllegalStateException("backpack in the Accessories back slot does not supply air");
            return true;
        });

        // A second air source on the chest: Create averages the bars, and the backpack has to count in that too.
        steps.add(onServer(server -> {
            ItemStack backtank = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", "copper_backtank")));
            backtank.set(com.simibubi.create.AllDataComponents.BACKTANK_AIR, dev.jensh.backtankupgrade.BacktankTier.BASIC.capacity());
            server.getPlayerList().getPlayers().get(0).setItemSlot(EquipmentSlot.CHEST, backtank);
        }));
        pause(40);
        steps.add((mc, server) -> {
            ItemStack tool = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", "potato_cannon")));
            int sources = com.simibubi.create.content.equipment.armor.BacktankUtil.getAllWithAir(mc.player).size();
            int width = com.simibubi.create.content.equipment.armor.BacktankUtil.getBarWidth(tool, 200);
            report.add("two sources: count=" + sources + " tool bar width=" + width);
            if (sources != 2 || width != 9) throw new IllegalStateException("bar is wrong with a backtank and a backpack worn together");
            return true;
        });
    }

    private static String describe(net.minecraft.world.entity.player.Player player) {
        List<String> seen = new ArrayList<>();
        net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventory, identifier, slot) -> {
            seen.add(inventory + "/" + identifier + "/" + slot + " tank=" + backpack.has(dev.jensh.backtankupgrade.ModContent.TANK) + " air=" + Rig.air(backpack));
            return false;
        });
        return "backpacks=" + seen + " sources=" + com.simibubi.create.content.equipment.armor.BacktankUtil.getAllWithAir(player).size();
    }

    private void plan() {
        if (net.neoforged.fml.ModList.get().isLoaded("accessories")) {
            planAccessories();
            return;
        }
        steps.add((mc, server) -> {
            mc.options.hideGui = true;
            mc.options.fov().set(40);
            return true;
        });
        steps.add(onServer(server -> {
            ServerLevel level = server.overworld();
            level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            level.setDayTime(5000);
            level.setWeatherParameters(100000, 0, false, false);
            ground = level.getChunk(0, 0).getHeight(Heightmap.Types.MOTION_BLOCKING, 8, 8) + 1;
            view(server, origin(), 0, 1.2, -4.5);
        }));
        pause(40);
        steps.add(onServer(server -> build(server.overworld())));

        // Front of the row: plain, basic idle, basic charging, advanced charging, basic above a battery.
        steps.add(onServer(server -> view(server, origin().above(), 0.3, 1.4, -5.2)));
        pause(60);
        shot("row-front");
        steps.add(onServer(server -> view(server, origin().above(), 3.2, 2.2, -3.6)));
        pause(20);
        shot("row-angle");
        steps.add(onServer(server -> view(server, origin().east(1), 0.9, 0.9, -1.9)));
        pause(20);
        shot("charging-close");
        steps.add(onServer(server -> view(server, origin().west(1), -1.3, 1.0, -1.6)));
        pause(20);
        shot("idle-close");
        steps.add(onServer(server -> view(server, origin().east(2), 0.2, 2.4, 0.3)));
        pause(20);
        shot("top");

        // The four facings, to check the tank turns with the backpack.
        steps.add(onServer(server -> view(server, origin().south(6).above(), 3.4, 2.6, -3.4)));
        pause(40);
        shot("facings");

        // Worn, seen from behind and from the side.
        steps.add(onServer(server -> view(server, origin().north(8).above(), 0.4, 0.9, 3.4)));
        pause(40);
        shot("worn-back");
        steps.add(onServer(server -> view(server, origin().north(8).above(), 3.0, 0.9, 1.6)));
        pause(20);
        shot("worn-side");
        steps.add(onServer(server -> view(server, origin().north(8).east(4).above(), 0, 0.2, 2.2)));
        pause(20);
        shot("items");

        steps.add(onServer(server -> view(server, origin().north(8).east(4).above(2), 0.5, 0.2, 3.4)));
        pause(20);
        shot("items-all");
        steps.add(onServer(server -> report.add("air basic=" + Rig.air(backpackAt(server, origin().east(1)))
            + " advanced=" + Rig.air(backpackAt(server, origin().east(2))))));

        // A fast shaft: a steady stream of air particles, then the burst when the tank is full.
        BlockPos fast = new BlockPos(8, 0, 8).east(8);
        steps.add(onServer(server -> {
            BlockPos pos = fast.atY(ground);
            int nearlyFull = dev.jensh.backtankupgrade.BacktankTier.BASIC.capacity() - 300;
            Rig.place(server.overworld(), pos, Direction.NORTH, Rig.backpack(Rig.basic(nearlyFull)));
            Rig.shaftAbove(server.overworld(), pos, 256);
            view(server, pos, 0.8, 1.0, -2.6);
        }));
        pause(30);
        shot("stream");
        // 300 air at 5 per tick is 60 ticks; the screenshots straddle the moment it fills.
        for (int frame = 0; frame < 5; frame++) {
            pause(frame == 0 ? 6 : 0);
            steps.add(onServer(server -> report.add("air fast=" + Rig.air(backpackAt(server, fast.atY(ground))))));
            shot("burst-" + frame);
        }

        // Worn by the real client player: an air tool's charge bar has to show the backpack's air (a third full here).
        steps.add(onServer(server -> server.getPlayerList().getPlayers().get(0)
            .setItemSlot(EquipmentSlot.CHEST, Rig.backpack(Rig.basic(dev.jensh.backtankupgrade.BacktankTier.BASIC.capacity() / 3)))));
        pause(20);
        steps.add((mc, server) -> {
            ItemStack tool = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", "potato_cannon")));
            boolean visible = com.simibubi.create.content.equipment.armor.BacktankUtil.isBarVisible(tool, 200);
            int width = com.simibubi.create.content.equipment.armor.BacktankUtil.getBarWidth(tool, 200);
            int color = com.simibubi.create.content.equipment.armor.BacktankUtil.getBarColor(tool, 200);
            report.add("tool bar visible=" + visible + " width=" + width + " color=" + Integer.toHexString(color));
            if (!visible || width != 4 || color != 0xEFEFEF) throw new IllegalStateException("air tool bar does not show the worn backpack's air: " + report.getLast());
            return true;
        });
    }

    private static ItemStack backpackAt(MinecraftServer server, BlockPos pos) {
        return ((net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity) server.overworld().getBlockEntity(pos)).getBackpackWrapper().getBackpack();
    }

    private void build(ServerLevel level) {
        BlockPos origin = origin();
        for (int x = -12; x <= 12; x++) {
            for (int z = -14; z <= 12; z++) level.setBlock(origin.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
        }
        // Row, all facing the camera (north).
        Rig.place(level, origin.west(2), Direction.NORTH, new ItemStack(ModItems.BACKPACK.get()));
        Rig.place(level, origin.west(1), Direction.NORTH, Rig.backpack(Rig.basic(0)));
        Rig.place(level, origin.east(1), Direction.NORTH, Rig.backpack(Rig.basic(0)));
        Rig.shaftAbove(level, origin.east(1), 32);
        Rig.place(level, origin.east(2), Direction.NORTH, Rig.backpack(Rig.advanced(0)));
        Rig.shaftAbove(level, origin.east(2), 64);
        Rig.place(level, origin.east(4), Direction.NORTH, Rig.backpack(ModItems.IRON_BACKPACK.get(), Rig.basic(0), new ItemStack(ModItems.BATTERY_UPGRADE.get())));

        // One per facing around a pillar.
        BlockPos ring = origin.south(6);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Rig.place(level, ring.relative(facing, 2), facing, Rig.backpack(facing.getAxis() == Direction.Axis.X ? Rig.advanced(0) : Rig.basic(0)));
        }

        // Armour stands with their backs to the camera.
        BlockPos stage = origin.north(8);
        stand(level, stage.west(1), Rig.backpack(Rig.basic(400)));
        stand(level, stage.east(1), Rig.backpack(Rig.advanced(400)));

        // Item frames on a wall.
        BlockPos wall = stage.east(4);
        ItemStack[] shown = {Rig.backpack(Rig.basic(0)), Rig.backpack(Rig.advanced(0)), Rig.basic(450), Rig.advanced(900)};
        for (int index = 0; index < shown.length; index++) {
            BlockPos behind = wall.offset(index % 2, 1 - index / 2, 0).above();
            level.setBlock(behind, Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            ItemFrame frame = new ItemFrame(level, behind.south(), Direction.SOUTH);
            frame.setItem(shown[index], false);
            level.addFreshEntity(frame);
        }
    }

    private static void stand(ServerLevel level, BlockPos pos, ItemStack backpack) {
        ArmorStand stand = EntityType.ARMOR_STAND.create(level);
        stand.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 180, 0);
        stand.setYBodyRot(180);
        stand.setYHeadRot(180);
        stand.setNoGravity(true);
        stand.setItemSlot(EquipmentSlot.CHEST, backpack);
        stand.setHeadPose(new Rotations(0, 0, 0));
        level.addFreshEntity(stand);
    }

    private void pause(int ticks) {
        steps.add((mc, server) -> {
            wait = ticks;
            return true;
        });
    }

    private void shot(String name) {
        pause(10);
        steps.add((mc, server) -> {
            Files.createDirectories(out);
            Screenshot.grab(out.toFile(), name + ".png", mc.getMainRenderTarget(), message -> {});
            System.out.println("[showcase] shot " + name);
            wait = 5;
            return true;
        });
    }

    private Step onServer(Consumer<MinecraftServer> action) {
        return (mc, server) -> {
            CompletableFuture.runAsync(() -> action.accept(server), server).join();
            return true;
        };
    }

    /** First air block above the ground in the middle of the scene. */
    private BlockPos origin() {
        return new BlockPos(8, ground, 8);
    }

    /** Puts the camera at an offset from the target, looking at it. */
    private void view(MinecraftServer server, BlockPos target, double dx, double dy, double dz) {
        ServerPlayer player = server.getPlayerList().getPlayers().get(0);
        player.setGameMode(GameType.SPECTATOR);
        double x = target.getX() + 0.5 + dx, y = target.getY() + 0.5 + dy, z = target.getZ() + 0.5 + dz;
        float yaw = (float) Math.toDegrees(Math.atan2(dx, -dz));
        float pitch = (float) Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        player.teleportTo(server.overworld(), x, y - player.getEyeHeight(), z, yaw, pitch);
    }
}
