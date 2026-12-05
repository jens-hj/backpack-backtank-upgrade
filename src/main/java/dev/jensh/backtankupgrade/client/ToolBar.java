package dev.jensh.backtankupgrade.client;

import com.simibubi.create.content.equipment.armor.BacktankUtil;
import dev.jensh.backtankupgrade.BackpackAir;
import dev.jensh.backtankupgrade.ModContent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** The charge bar Create draws on air tools, worked out with backpacks counted by their tank instead of their item. */
public final class ToolBar {
    /** Bar width in pixels, or -1 when no backpack is involved and Create's own answer stands. */
    public static int width() {
        Player player = Minecraft.getInstance().player;
        if (player == null) return -1;
        List<ItemStack> sources = BacktankUtil.getAllWithAir(player);
        if (sources.stream().noneMatch(source -> source.has(ModContent.TANK))) return -1;
        int sum = 0;
        for (ItemStack source : sources) sum += source.has(ModContent.TANK) ? BackpackAir.barWidth(source) : source.getItem().getBarWidth(source);
        return Math.round((float) sum / sources.size());
    }

    private ToolBar() {
    }
}
