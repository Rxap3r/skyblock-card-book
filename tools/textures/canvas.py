"""The drawing surface and the colours. One pixel here is one pixel of Minecraft's menus."""
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image

OUT = Path(__file__).parents[2] / "src/main/resources/assets/skyblock-card-book/textures/gui/sprites"
DITHER = np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]) / 16 - 0.47

LEATHER = ["1a0708", "3a1012", "5e1c1a", "7e2a22", "9c3d2c", "c25d3e"]
GOLD = ["3a1d06", "8a5618", "cf9430", "f2c659", "fff0b0"]
PAPER = ["5c4024", "8f6c3e", "bd9860", "d9ba82", "e9d29f", "f3e3b9", "fbf0d0"]
INK = "4a2c16"

TIERS = ["common", "uncommon", "rare", "very_rare", "insane", "holo"]
# The frame of each tier, from its dark outline to its brightest light: worn iron, mossy bronze, steel, amethyst, ruby, gold.
METAL = {
    "common": ["17120e", "3a3029", "62564a", "8d8071", "c0b4a2", "fff3e0"],
    "uncommon": ["0c1a10", "284a2a", "4c7a42", "7fae62", "c2e09a", "efffe4"],
    "rare": ["0b1626", "23405f", "3f6b94", "6fa3c9", "b4dcf0", "f0fcff"],
    "very_rare": ["170826", "3f1a70", "6a2fae", "9c5be0", "cf9cff", "f8e8ff"],
    "insane": ["24040c", "6a0f1e", "a82424", "e2532e", "ff9a4d", "ffe9a8"],
    "holo": ["2c1604", "7a4a0e", "bd821c", "f0bc3e", "ffe88a", "fffbe0"],
}


def rgb(color):
    if isinstance(color, str):
        return np.array([int(color[i:i + 2], 16) for i in (0, 2, 4)], float)
    return color


def ramp(colors, t):
    """One of the colours, without mixing. t goes from 0 to 1."""
    return rgb(colors[int(round(min(max(t, 0), 1) * (len(colors) - 1)))])


def mix(colors, t):
    t = min(max(t, 0), 0.9999) * (len(colors) - 1)
    i = int(t)
    return rgb(colors[i]) * (1 - t + i) + rgb(colors[i + 1]) * (t - i)


def dither(x, y):
    return DITHER[y % 4, x % 4]


class Canvas:
    def __init__(self, width, height):
        self.w, self.h = width, height
        self.p = np.zeros((height, width, 4), float)

    def dot(self, x, y, color, alpha=1.0):
        x, y = int(x), int(y)
        if not (0 <= x < self.w and 0 <= y < self.h) or alpha <= 0:
            return
        old = self.p[y, x]
        under = old[3] / 255 * (1 - alpha)
        total = alpha + under
        self.p[y, x, :3] = (rgb(color) * alpha + old[:3] * under) / total
        self.p[y, x, 3] = total * 255

    def rect(self, x, y, w, h, color, alpha=1.0):
        for j in range(int(y), int(y + h)):
            for i in range(int(x), int(x + w)):
                self.dot(i, j, color, alpha)

    def box(self, x, y, w, h, color, alpha=1.0, shaded=None):
        """An outline. The lower and right side can have another colour."""
        shaded = shaded or color
        self.rect(x, y, w, 1, color, alpha)
        self.rect(x, y + 1, 1, h - 1, color, alpha)
        self.rect(x + 1, y + h - 1, w - 1, 1, shaded, alpha)
        self.rect(x + w - 1, y + 1, 1, h - 2, shaded, alpha)

    def line(self, x0, y0, x1, y1, color, thick=1, alpha=1.0):
        steps = max(1, int(max(abs(x1 - x0), abs(y1 - y0))))
        for i in range(steps + 1):
            x, y = x0 + (x1 - x0) * i / steps, y0 + (y1 - y0) * i / steps
            self.rect(x, y, max(1, round(thick)), max(1, round(thick)), color, alpha)

    def triangle(self, middle, top, width, height, color, alpha=1.0):
        for j in range(int(height)):
            half = width / 2 * (j + 1) / height
            self.rect(round(middle - half), top + j, max(1, round(2 * half)), 1, color, alpha)

    def gem(self, cx, cy, r, outline, dark, middle, light):
        for dy in range(-r, r + 1):
            for dx in range(-r, r + 1):
                d = abs(dx) + abs(dy)
                if d <= r:
                    self.dot(cx + dx, cy + dy, outline if d == r else light if dx < 0 and dy < 0
                             else middle if dx + dy < 1 else dark)

    def clear_corners(self, size):
        for i in range(size):
            for j in range(size - i):
                for x, y in ((i, j), (self.w - 1 - i, j), (i, self.h - 1 - j), (self.w - 1 - i, self.h - 1 - j)):
                    self.p[y, x] = 0

    def save(self, name, nine_slice=None):
        file = OUT / (name + ".png")
        file.parent.mkdir(parents=True, exist_ok=True)
        Image.fromarray(self.p.clip(0, 255).round().astype(np.uint8), "RGBA").save(file, optimize=True)
        if nine_slice:
            scaling = {"type": "nine_slice", "width": self.w, "height": self.h, "border": nine_slice}
            Path(str(file) + ".mcmeta").write_text(json.dumps({"gui": {"scaling": scaling}}, indent=2) + "\n")
