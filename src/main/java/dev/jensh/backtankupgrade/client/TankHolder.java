package dev.jensh.backtankupgrade.client;

import dev.jensh.backtankupgrade.BacktankTier;

import javax.annotation.Nullable;

/** Implemented by the backpack's baked model: remembers the tank of the item stack about to be drawn. */
public interface TankHolder {
    void backtankUpgrade$setTank(@Nullable BacktankTier tier);
}
