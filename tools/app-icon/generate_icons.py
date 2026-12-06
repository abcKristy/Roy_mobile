"""Export the original Figma SVG to platform launcher assets.

Run from any directory with Python, PyMuPDF and Pillow installed.
Android applies its own adaptive mask; iOS requires an opaque square source.
"""
import io
from pathlib import Path

import pymupdf
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
SOURCE = Path(__file__).with_name("launcher-mark.svg")
BEIGE = (244, 237, 227, 255)  # Figma mark background: #F4EDE3
ANDROID_RES = ROOT / "androidApp/src/main/res"
DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}


def render_mark(size: int) -> Image.Image:
    with pymupdf.open(stream=SOURCE.read_bytes(), filetype="svg") as svg:
        with pymupdf.open("pdf", svg.convert_to_pdf()) as document:
            page = document[0]
            pixmap = page.get_pixmap(
                matrix=pymupdf.Matrix(size / page.rect.width, size / page.rect.height),
                alpha=True,
            )
            # PNG decoding preserves straight alpha at antialiased SVG edges.
            return Image.open(io.BytesIO(pixmap.tobytes("png"))).convert("RGBA")


def opaque_mark(size: int) -> Image.Image:
    background = Image.new("RGBA", (size, size), BEIGE)
    return Image.alpha_composite(background, render_mark(size)).convert("RGB")


for density, scale in DENSITIES.items():
    legacy = ANDROID_RES / f"mipmap-{density}"
    legacy.mkdir(parents=True, exist_ok=True)
    for name in ("ic_launcher.png", "ic_launcher_round.png"):
        opaque_mark(round(48 * scale)).save(legacy / name)

    # 108dp adaptive layer, with the original mark in the central 72dp.
    # The artwork fits within the 66dp safe region for launcher masks.
    canvas = Image.new("RGBA", (round(108 * scale),) * 2)
    mark = render_mark(round(72 * scale))
    inset = round(18 * scale)
    canvas.alpha_composite(mark, (inset, inset))
    foreground = ANDROID_RES / f"drawable-{density}"
    foreground.mkdir(parents=True, exist_ok=True)
    canvas.save(foreground / "ic_launcher_foreground_bitmap.png")

opaque_mark(1024).save(
    ROOT / "iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png"
)
