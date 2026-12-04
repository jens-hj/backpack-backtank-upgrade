package dev.jensh.backtankupgrade;

import com.simibubi.create.content.equipment.armor.BacktankUtil;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@Mod(BacktankUpgrade.ID)
public final class BacktankUpgrade {
    public static final String ID = "backtank_upgrade";

    public BacktankUpgrade(IEventBus bus, ModContainer container) {
        ModContent.register(bus);
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> BacktankUtil.addBacktankSupplier(BackpackAir::wornSources)));
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) -> BackpackAir.dropStaleTank(event.getEntity()));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
