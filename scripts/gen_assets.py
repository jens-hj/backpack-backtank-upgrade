#!/usr/bin/env python3
"""Draws the upgrade item textures and the mod icon as original 16x16 pixel art."""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/backtank_upgrade"

COPPER = {"l": (236, 163, 116), "m": (203, 118, 68), "d": (142, 74, 40), "b": (104, 52, 30)}
NETHERITE = {"l": (118, 108, 114), "m": (77, 68, 73), "d": (49, 42, 46), "b": (232, 190, 84)}
STEEL = {"S": (196, 200, 208), "s": (128, 133, 144)}

# Upgrade plate with a small backtank on it: valve on top, two bands around the tank.
UPGRADE = [
    "................",
    ".pPPPPPPPPPPPPp.",
    ".Pooooo..oooooP.",
    ".PooooSSSSooooP.",
    ".PoooolmmdooooP.",
    ".PooollmmmdoooP.",
    ".PooobbbbbboooP.",
    ".PooollmmmdoooP.",
    ".PooollmmmdoooP.",
    ".PooollmmmdoooP.",
    ".PooobbbbbboooP.",
    ".PooollmmmdoooP.",
    ".PoooodmmdooooP.",
    ".PooooooooooooP.",
    ".pPPPPPPPPPPPPp.",
    "................",
]

# Backpack seen from behind with the tank strapped on and the shaft input on top.
ICON = [
    "gggggggggggggggg",
    "gggggggSSggggggg",
    "ggggggsSSsgggggg",
    "ggggBBBBBBBBgggg",
    "gggBTTTTTTTTBggg",
    "gggBTTlmmdTTBggg",
    "gggBTllmmmdTBggg",
    "gggBTbbbbbbTBggg",
    "ggBBTllmmmdTBBgg",
    "ggBtTllmmmdTtBgg",
    "ggBtTbbbbbbTtBgg",
    "ggBtTllmmmdTtBgg",
    "ggBBTTdmmdTTBBgg",
    "gggBTTTTTTTTBggg",
    "ggggBBBBBBBBgggg",
    "gggggggggggggggg",
]


def draw(rows, palette):
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != ".":
                image.putpixel((x, y), palette[key] + (255,))
    return image


def upgrade(tank, plate, edge, corner):
    return draw(UPGRADE, {**tank, **STEEL, "o": plate, "P": edge, "p": corner})


def main():
    (ASSETS / "textures/item").mkdir(parents=True, exist_ok=True)
    upgrade(COPPER, (58, 62, 74), (112, 118, 134), (84, 89, 102)).save(ASSETS / "textures/item/backtank_upgrade.png")
    upgrade(NETHERITE, (40, 38, 46), (232, 190, 84), (170, 132, 52)).save(ASSETS / "textures/item/advanced_backtank_upgrade.png")
    icon = draw(ICON, {**COPPER, **STEEL, "g": (38, 70, 83), "B": (74, 46, 30), "T": (150, 96, 58), "t": (118, 74, 44)})
    icon.resize((128, 128), Image.NEAREST).save(ASSETS / "icon.png")
    (ROOT / "docs").mkdir(exist_ok=True)
    icon.resize((512, 512), Image.NEAREST).save(ROOT / "docs/icon.png")
    # Contact sheet for eyeballing the result.
    sheet = Image.new("RGBA", (16 * 3, 16), (90, 90, 90, 255))
    for index, name in enumerate(["textures/item/backtank_upgrade.png", "textures/item/advanced_backtank_upgrade.png"]):
        sheet.alpha_composite(Image.open(ASSETS / name), (index * 16, 0))
    sheet.alpha_composite(icon, (32, 0))
    (ROOT / "build").mkdir(exist_ok=True)
    sheet.resize((16 * 3 * 16, 16 * 16), Image.NEAREST).save(ROOT / "build/assets-preview.png")


if __name__ == "__main__":
    main()
