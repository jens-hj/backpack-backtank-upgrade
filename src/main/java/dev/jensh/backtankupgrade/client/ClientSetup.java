package dev.jensh.backtankupgrade.client;

import com.simibubi.create.AllDataComponents;
import dev.jensh.backtankupgrade.BackpackAir;
import dev.jensh.backtankupgrade.BacktankTier;
import dev.jensh.backtankupgrade.BacktankUpgrade;
import dev.jensh.backtankupgrade.ModContent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;

@Mod(value = BacktankUpgrade.ID, dist = Dist.CLIENT)
public final class ClientSetup {
    public ClientSetup(IEventBus bus) {
        bus.addListener(TankModels::register);
        bus.addListener((ModelEvent.BakingCompleted event) -> TankModels.clear());
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) -> {
            ItemStack stack = event.getItemStack();
            BacktankTier tier = stack.get(ModContent.TANK.get());
            if (tier != null && stack.getItem() instanceof BackpackItem) {
                event.getToolTip().add(Math.min(1, event.getToolTip().size()), BackpackAir.airLine(stack.getOrDefault(AllDataComponents.BACKTANK_AIR, 0), tier.capacity()));
            }
        });
    }
}
