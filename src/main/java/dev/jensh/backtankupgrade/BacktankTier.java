package dev.jensh.backtankupgrade;

import com.mojang.serialization.Codec;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum BacktankTier implements StringRepresentable {
    BASIC("basic"),
    ADVANCED("advanced");

    public static final Codec<BacktankTier> CODEC = StringRepresentable.fromEnum(BacktankTier::values);
    public static final StreamCodec<ByteBuf, BacktankTier> STREAM_CODEC = ByteBufCodecs.BOOL.map(advanced -> advanced ? ADVANCED : BASIC, tier -> tier == ADVANCED);

    private final String name;

    BacktankTier(String name) {
        this.name = name;
    }

    /** Air units this tier holds; follows Create's own backtank setting. */
    public int capacity() {
        int backtank = BacktankUtil.maxAirWithoutEnchants();
        return this == BASIC ? backtank : (int) Math.round(backtank * Config.ADVANCED_CAPACITY.get());
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
