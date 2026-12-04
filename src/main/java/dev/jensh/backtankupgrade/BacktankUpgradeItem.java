package dev.jensh.backtankupgrade;

import com.simibubi.create.AllDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import javax.annotation.Nullable;
import java.util.List;

public class BacktankUpgradeItem extends UpgradeItemBase<BacktankUpgradeWrapper> {
    public static final UpgradeType<BacktankUpgradeWrapper> TYPE = new UpgradeType<>(BacktankUpgradeWrapper::new);
    // One backtank per backpack, enforced by the conflict below rather than a count limit.
    private static final IUpgradeCountLimitConfig NO_LIMIT = new IUpgradeCountLimitConfig() {
        @Override
        public int getMaxUpgradesPerStorage(String storageType, @Nullable ResourceLocation upgradeRegistryName) {
            return Integer.MAX_VALUE;
        }

        @Override
        public int getMaxUpgradesInGroupPerStorage(String storageType, UpgradeGroup upgradeGroup) {
            return Integer.MAX_VALUE;
        }
    };
    private static final List<UpgradeConflictDefinition> CONFLICTS = List.of(new UpgradeConflictDefinition(
        BacktankUpgradeItem.class::isInstance, 0, Component.translatable("gui.backtank_upgrade.error.one_per_backpack")));

    private final BacktankTier tier;

    public BacktankUpgradeItem(BacktankTier tier) {
        super(NO_LIMIT);
        this.tier = tier;
    }

    public BacktankTier tier() {
        return tier;
    }

    @Override
    public UpgradeType<BacktankUpgradeWrapper> getType() {
        return TYPE;
    }

    @Override
    public List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return CONFLICTS;
    }

    @Override
    public boolean isCompatibleWith(IStorageWrapper storageWrapper) {
        return storageWrapper instanceof IBackpackWrapper;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(BackpackAir.airLine(stack.getOrDefault(AllDataComponents.BACKTANK_AIR, 0), tier.capacity()));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getOrDefault(AllDataComponents.BACKTANK_AIR, 0) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * Mth.clamp(stack.getOrDefault(AllDataComponents.BACKTANK_AIR, 0) / (float) tier.capacity(), 0, 1));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return ChatFormatting.WHITE.getColor();
    }
}
