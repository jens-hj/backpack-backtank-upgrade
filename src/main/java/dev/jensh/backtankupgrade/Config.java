package dev.jensh.backtankupgrade;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue ADVANCED_CAPACITY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ADVANCED_CAPACITY = builder
            .comment("Air capacity of the Advanced Backtank Upgrade, as a multiple of Create's backtank capacity (airInBacktank).",
                "The basic upgrade always holds exactly one backtank. The default of 2 matches a backtank enchanted with Capacity III.")
            .defineInRange("advancedCapacityMultiplier", 2.0, 1.0, 64.0);
        SPEC = builder.build();
    }

    private Config() {
    }
}
