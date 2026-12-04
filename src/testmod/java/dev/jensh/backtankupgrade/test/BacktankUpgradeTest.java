package dev.jensh.backtankupgrade.test;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("backtank_upgrade_test")
public final class BacktankUpgradeTest {
    public BacktankUpgradeTest() {
        if (FMLEnvironment.dist.isClient() && System.getProperty("backtankupgrade.showcase") != null) Showcase.register();
    }
}
