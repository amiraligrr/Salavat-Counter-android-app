#!/usr/bin/env python3
"""Derive Android launcher/app assets from the supplied Icon.png.

The original artwork is read-only and is never overwritten. Requires Pillow.

Run from the repository root:
    python3 tools/generate-icons.py
"""
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SOURCE = ROOT / "Icon.png"
RES = ROOT / "app/src/main/res"

if not SOURCE.exists():
    raise SystemExit(f"Missing supplied icon at {SOURCE}")

src = Image.open(SOURCE).convert("RGBA")
width, height = src.size
if width != height:
    raise SystemExit("The supplied icon should be square")

# The artwork already has a rounded-square composition and transparent/black corners.
scale = 4
mask = Image.new("L", (width * scale, height * scale), 0)
ImageDraw.Draw(mask).rounded_rectangle(
    [0, 0, width * scale - 1, height * scale - 1],
    radius=248 * scale,
    fill=255,
)
icon = src.copy()
icon.putalpha(mask.resize((width, height), Image.LANCZOS))

RES.joinpath("drawable-nodpi").mkdir(parents=True, exist_ok=True)

icon.resize((512, 512), Image.LANCZOS).save(
    RES / "drawable-nodpi/brand_mark.png", optimize=True
)

foreground = Image.new("RGBA", (1024, 1024), (0, 0, 0, 0))
foreground.alpha_composite(icon.resize((700, 700), Image.LANCZOS), (162, 162))
foreground.save(RES / "drawable-nodpi/ic_launcher_foreground.png", optimize=True)

for folder, size in {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}.items():
    target = RES / folder
    target.mkdir(parents=True, exist_ok=True)
    legacy = icon.resize((size, size), Image.LANCZOS)
    legacy.save(target / "ic_launcher.png", optimize=True)
    legacy.save(target / "ic_launcher_round.png", optimize=True)

print("Derived launcher, adaptive foreground and in-app mark from Icon.png.")
