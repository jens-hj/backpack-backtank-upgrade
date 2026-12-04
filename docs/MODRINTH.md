# Backpack Backtank Upgrade

Wear your [Sophisticated Backpack](https://modrinth.com/mod/sophisticated-backpacks) and breathe from it too. This adds two upgrades that turn a backpack into a [Create](https://modrinth.com/mod/create) backtank, so the diving helmet, the extendo grip, the potato cannon and everything else that runs on pressurized air work straight from the backpack on your back.

![Two armour stands seen from behind, each wearing a backpack with a small backtank mounted on its front: one copper, one netherite](https://raw.githubusercontent.com/jens-hj/backpack-backtank-upgrade/main/docs/page/worn.jpg)

## The upgrades

- **Backtank Upgrade** holds as much air as a Copper Backtank.
- **Advanced Backtank Upgrade** holds twice that. It is made from the basic one in a smithing table with a netherite upgrade template and a netherite ingot.

One backtank fits per backpack. The air belongs to the upgrade: take it out and it keeps its charge, put it in another backpack and the air moves with it. The backpack's tooltip shows how full the tank is.

![Item frames showing a backpack with a copper tank, a backpack with a netherite tank, and the two upgrade items](https://raw.githubusercontent.com/jens-hj/backpack-backtank-upgrade/main/docs/page/items.jpg)

## Charging

Charge it the way you charge a backtank: put the backpack down and bring rotation in from the top. A shaft, motor or any other Create part with a shaft end pointing down at the backpack will do. Faster rotation fills it faster, at the same rate as a real backtank.

A rotation input appears on top of the backpack and turns with the shaft, and the cogs on the tank spin while it fills.

![A placed backpack with a shaft coming down into the rotation input on its top, and wisps of air around the tank](https://raw.githubusercontent.com/jens-hj/backpack-backtank-upgrade/main/docs/page/charging.jpg)

When the tank is full you get the same puff of air and sound as a backtank.

![The same backpack at the moment it finishes filling, with a burst of white particles](https://raw.githubusercontent.com/jens-hj/backpack-backtank-upgrade/main/docs/page/full.jpg)

## Good to know

- The backpack has to be worn in the chest slot or a back accessory slot (Curios or Accessories) to supply air, the same places Sophisticated Backpacks lets you wear it.
- The backpack does not join the kinetic network, so charging it puts no stress on your contraption.
- The advanced tank does not let you walk in lava. That comes from wearing netherite diving gear, not from the tank.
- Server owners can change how much the advanced tank holds with `advancedCapacityMultiplier` in `backtank_upgrade-server.toml`. Create's own backtank capacity setting applies to both upgrades.

![Placed backpacks with copper and netherite tanks, two of them being charged through shafts from above](https://raw.githubusercontent.com/jens-hj/backpack-backtank-upgrade/main/docs/page/placed.jpg)

## Requirements

NeoForge 1.21.1 with Create 6.0.10 or newer, Sophisticated Backpacks and Sophisticated Core. Needed on both the client and the server.

The tank on the backpack is drawn from Create's own backtank models at runtime, so resource packs that restyle the backtank restyle this too.
