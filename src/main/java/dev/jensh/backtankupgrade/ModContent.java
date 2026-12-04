package dev.jensh.backtankupgrade;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModContent {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BacktankUpgrade.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, BacktankUpgrade.ID);
    private static final ResourceKey<CreativeModeTab> BACKPACKS_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "main"));

    /** On a backpack: which backtank upgrade is installed. The air itself sits in Create's own backtank_air component. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BacktankTier>> TANK = COMPONENTS.registerComponentType("tank",
        builder -> builder.persistent(BacktankTier.CODEC).networkSynchronized(BacktankTier.STREAM_CODEC));

    public static final DeferredItem<BacktankUpgradeItem> BACKTANK_UPGRADE = ITEMS.register("backtank_upgrade", () -> new BacktankUpgradeItem(BacktankTier.BASIC));
    public static final DeferredItem<BacktankUpgradeItem> ADVANCED_BACKTANK_UPGRADE = ITEMS.register("advanced_backtank_upgrade", () -> new BacktankUpgradeItem(BacktankTier.ADVANCED));

    static void register(IEventBus bus) {
        ITEMS.register(bus);
        COMPONENTS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == BACKPACKS_TAB) {
                event.accept(BACKTANK_UPGRADE);
                event.accept(ADVANCED_BACKTANK_UPGRADE);
            }
        });
    }

    private ModContent() {
    }
}
