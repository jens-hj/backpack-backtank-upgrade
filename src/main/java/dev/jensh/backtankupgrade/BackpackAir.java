package dev.jensh.backtankupgrade;

import com.simibubi.create.AllDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class BackpackAir {
    /** Backpacks with a backtank that the entity is wearing: chest slot, or any Curios or Accessories slot. */
    public static List<ItemStack> wornSources(LivingEntity entity) {
        List<ItemStack> sources = new ArrayList<>(1);
        forEachWorn(entity, backpack -> {
            if (backpack.has(ModContent.TANK)) sources.add(backpack);
        });
        return sources;
    }

    /** Every backpack the entity wears, each one once even when several lookups report the same slot. */
    private static void forEachWorn(LivingEntity entity, Consumer<ItemStack> action) {
        List<ItemStack> seen = new ArrayList<>(1);
        Consumer<ItemStack> once = stack -> {
            if (!(stack.getItem() instanceof BackpackItem) || seen.stream().anyMatch(known -> known == stack)) return;
            seen.add(stack);
            action.accept(stack);
        };
        once.accept(entity.getItemBySlot(EquipmentSlot.CHEST));
        if (entity instanceof Player player) {
            PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, inventory, identifier, slot) -> {
                if (isWorn(inventory)) once.accept(backpack);
                return false;
            });
        }
        AccessorySlots.forEach(entity, once);
    }

    private static boolean isWorn(String inventory) {
        return !PlayerInventoryProvider.MAIN_INVENTORY.equals(inventory) && !PlayerInventoryProvider.OFFHAND_INVENTORY.equals(inventory);
    }

    /** Safety net: a worn backpack that claims a tank but no longer holds the upgrade stops being an air source. */
    static void dropStaleTank(Player player) {
        if (player.level().isClientSide || player.tickCount % 100 != 0) return;
        forEachWorn(player, backpack -> {
            if (backpack.has(ModContent.TANK) && !holdsUpgrade(backpack)) {
                backpack.remove(ModContent.TANK);
                backpack.remove(AllDataComponents.BACKTANK_AIR);
            }
        });
    }

    private static boolean holdsUpgrade(ItemStack backpack) {
        IItemHandler upgrades = BackpackWrapper.fromStack(backpack).getUpgradeHandler();
        for (int slot = 0; slot < upgrades.getSlots(); slot++) {
            if (upgrades.getStackInSlot(slot).getItem() instanceof BacktankUpgradeItem) return true;
        }
        return false;
    }

    /** Width of the 13 pixel charge bar for a backpack with a tank, the way a backtank item draws its own. */
    public static int barWidth(ItemStack backpack) {
        BacktankTier tier = backpack.get(ModContent.TANK.get());
        if (tier == null) return 0;
        return Math.round(13f * Mth.clamp(backpack.getOrDefault(AllDataComponents.BACKTANK_AIR, 0) / (float) tier.capacity(), 0, 1));
    }

    public static Component airLine(int air, int capacity) {
        int percent = capacity <= 0 ? 0 : Math.round(100f * Math.min(air, capacity) / capacity);
        // Create spends one unit of air per second of diving.
        return Component.translatable("tooltip.backtank_upgrade.air", percent, formatTime(air), formatTime(capacity)).withStyle(ChatFormatting.GRAY);
    }

    private static String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private BackpackAir() {
    }
}
