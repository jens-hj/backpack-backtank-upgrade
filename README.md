# Backpack Backtank Upgrade

NeoForge 1.21.1 mod that adds backtank upgrades for [Sophisticated Backpacks](https://modrinth.com/mod/sophisticated-backpacks), so a worn backpack supplies air to [Create](https://modrinth.com/mod/create) equipment. Player-facing description: [docs/MODRINTH.md](docs/MODRINTH.md).

## How it works

- Air lives on the backpack item in Create's `backtank_air` component, next to a `backtank_upgrade:tank` component that names the tier. Both sides see it without extra syncing. Installing the upgrade moves its air onto the backpack; removing it moves the air back.
- `BacktankUtil.addBacktankSupplier` makes worn backpacks an air source; a mixin on `BacktankUtil.maxAir` reports the tier's capacity.
- A placed backpack reads the speed of the kinetic block above it if that block has a shaft pointing down. It is not a kinetic block entity and adds no stress.
- Client mixins on Sophisticated Backpacks' baked model add Create's backtank model to the backpack's quads (item, worn and block), and a renderer mixin draws the spinning shaft input and cogs.

Sophisticated Backpacks and Sophisticated Core are all rights reserved: they are compile-only dependencies and none of their code or assets are included.

## Development

Toolchain comes from the nix flake.

```
nix develop -c ./gradlew build
nix develop -c ./gradlew runGameTestServer -PpackMods=<dir with create, sophisticatedcore and sophisticatedbackpacks jars>
nix develop -c python3 scripts/headless.py ./gradlew runShowcase -PpackMods=<dir>
```

`runShowcase` builds a scene in a fresh world on a virtual display, writes screenshots to `build/showcase`, and quits.
