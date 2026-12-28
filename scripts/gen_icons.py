#!/usr/bin/env python3
"""
Generate every raster app icon from the loop. mark: an open ring with a dot.

Usage:
  python3 scripts/gen_icons.py          # installer icons, as CI does
  python3 scripts/gen_icons.py --all    # also the in-app, store, Flatpak and iOS icons

logo.icns needs macOS, because iconutil ships with the Xcode Command Line Tools.
Keep the geometry in step with logo.svg and the Android vector drawables.
"""

import platform
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

REPO_ROOT = Path(__file__).parent.parent
RESOURCES = REPO_ROOT / "desktopApp" / "src" / "desktopMain" / "resources"

LIME = (0xCF, 0xFB, 0x52, 255)
INK = (0x18, 0x18, 0x18, 255)
WHITE = (255, 255, 255, 255)

# Fractions of the tile, measured from its centre.
CORNER, RADIUS, STROKE = 0.22, 0.247, 0.089
ARC_END, DOT, DOT_RADIUS = (-0.236, -0.071), (-0.147, -0.189), 0.052
RING_ONLY_SCALE = 1.6
# macOS icons sit inside a margin instead of filling the canvas.
MACOS_SCALE = 0.8

ICO_SIZES = [16, 32, 48, 64, 128, 256]
SUPERSAMPLE = 4


def draw_icon(size, glyph=LIME, tile=INK, scale=1.0, corner=CORNER):
    """The mark on a tile, or on transparency when tile is None."""
    from PIL import Image, ImageDraw
    from math import atan2, degrees

    canvas = size * SUPERSAMPLE
    unit = canvas * scale
    middle = canvas / 2
    image = Image.new("RGBA", (canvas, canvas), (*(tile or glyph)[:3], 0))
    draw = ImageDraw.Draw(image)

    def disc(offset, radius):
        x, y = middle + offset[0] * unit, middle + offset[1] * unit
        radius *= unit
        draw.ellipse([x - radius, y - radius, x + radius, y + radius], fill=glyph)

    if tile:
        edge = (canvas - unit) / 2
        draw.rounded_rectangle([edge, edge, canvas - edge - 1, canvas - edge - 1], corner * unit, fill=tile)
    outer = (RADIUS + STROKE / 2) * unit
    draw.arc(
        [middle - outer, middle - outer, middle + outer, middle + outer],
        -90,
        degrees(atan2(ARC_END[1], ARC_END[0])) % 360,
        fill=glyph,
        width=round(STROKE * unit),
    )
    disc((0, -RADIUS), STROKE / 2)
    disc(ARC_END, STROKE / 2)
    disc(DOT, DOT_RADIUS)
    return image.resize((size, size), Image.LANCZOS)


def save(image, path):
    image.save(path)
    print(f"  {path.relative_to(REPO_ROOT)}")


def write_macos_icns():
    with tempfile.TemporaryDirectory() as directory:
        iconset = Path(directory) / "icon.iconset"
        iconset.mkdir()
        for base in [16, 32, 128, 256, 512]:
            draw_icon(base, scale=MACOS_SCALE).save(iconset / f"icon_{base}x{base}.png")
            draw_icon(base * 2, scale=MACOS_SCALE).save(iconset / f"icon_{base}x{base}@2x.png")
        output = RESOURCES / "logo.icns"
        subprocess.run(["iconutil", "-c", "icns", str(iconset), "-o", str(output)], check=True)
        print(f"  {output.relative_to(REPO_ROOT)}")


def write_all():
    images = REPO_ROOT / "fastlane/metadata/android/en-US/images"
    save(draw_icon(512, glyph=INK, tile=None, scale=RING_ONLY_SCALE), RESOURCES / "logo_dark.png")
    save(
        draw_icon(512, glyph=WHITE, tile=None, scale=RING_ONLY_SCALE),
        REPO_ROOT / "shared/src/commonMain/composeResources/drawable/logo.png",
    )
    save(draw_icon(512, corner=0), REPO_ROOT / "assets/ic_launcher-playstore.png")
    save(draw_icon(512, corner=0), images / "icon.png")
    save(draw_icon(512), REPO_ROOT / "flatpak/com.metrolist.desktop.png")
    shutil.copyfile(RESOURCES / "logo.svg", REPO_ROOT / "flatpak/com.metrolist.desktop.svg")
    # iOS rejects icons with an alpha channel.
    save(draw_icon(1024, corner=0).convert("RGB"), REPO_ROOT / "iosApp/Assets.xcassets/AppIcon.appiconset/AppIcon.png")


def main():
    try:
        import PIL  # noqa: F401
    except ImportError as error:
        raise SystemExit("Pillow is required; install the pinned icon-generation dependency first") from error

    save(draw_icon(512), RESOURCES / "logo.png")
    save_ico = RESOURCES / "logo.ico"
    draw_icon(256).save(save_ico, format="ICO", sizes=[(size, size) for size in ICO_SIZES])
    print(f"  {save_ico.relative_to(REPO_ROOT)}")
    if platform.system() == "Darwin":
        write_macos_icns()
    if "--all" in sys.argv[1:]:
        write_all()


if __name__ == "__main__":
    main()
