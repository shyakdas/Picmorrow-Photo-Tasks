"""Draws the fixed test photos in fixtures/photos/ from the lines in fixtures/cases.yaml.

The photos are committed, so CI never runs this. Run it again only after changing a case's lines:

    pip install Pillow PyYAML
    python regression/tools/make_photos.py --font /path/to/DejaVuSans-Bold.ttf

Plain black text on white, well spaced, so on-device text recognition reads each line on its own.
"""

from __future__ import annotations

import argparse
from pathlib import Path

import yaml
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
CASES = ROOT / "fixtures" / "cases.yaml"
PHOTOS = ROOT / "fixtures" / "photos"
WIDTH, HEIGHT = 1080, 1440
LINE_GAP = 90
SIDE_MARGIN = 60


def fitted_font(draw: ImageDraw.ImageDraw, line: dict, font_path: str) -> ImageFont.FreeTypeFont:
    """The line's font at its size, made smaller until the line fits inside the side margins."""
    size = line["size"]
    font = ImageFont.truetype(font_path, size)
    while draw.textlength(line["text"], font=font) > WIDTH - 2 * SIDE_MARGIN:
        size -= 4
        font = ImageFont.truetype(font_path, size)
    return font


def draw_photo(lines: list[dict], font_path: str) -> Image.Image:
    image = Image.new("RGB", (WIDTH, HEIGHT), "white")
    draw = ImageDraw.Draw(image)
    fonts = [fitted_font(draw, line, font_path) for line in lines]
    heights = [draw.textbbox((0, 0), line["text"], font=font)[3] for line, font in zip(lines, fonts, strict=True)]
    y = (HEIGHT - sum(heights) - LINE_GAP * (len(lines) - 1)) // 2
    for line, font, height in zip(lines, fonts, heights, strict=True):
        width = draw.textlength(line["text"], font=font)
        draw.text(((WIDTH - width) / 2, y), line["text"], font=font, fill="black")
        y += height + LINE_GAP
    return image


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--font", required=True, help="path to a bold sans-serif TrueType font")
    args = parser.parse_args()

    PHOTOS.mkdir(parents=True, exist_ok=True)
    for case in yaml.safe_load(CASES.read_text(encoding="utf-8")):
        out = PHOTOS / case["photo"]
        draw_photo(case["lines"], args.font).save(out, "JPEG", quality=92)
        print(f"wrote {out.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
