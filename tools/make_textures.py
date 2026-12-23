"""Draws the mod's own textures: the book and the cards. All art here is original.

Run after a change, then commit the pictures:  python3 tools/make_textures.py
Needs Python 3 with numpy and Pillow. One pixel here is one pixel of Minecraft's menus.
"""
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image

OUT = Path(__file__).parent.parent / "src/main/resources/assets/skyblock-card-book/textures/gui/sprites"
BAYER = np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]) / 16

LEATHER = ["2a0f0e", "4a1a17", "6b2620", "86352a", "a3493a"]
GOLD = ["5c3510", "a86a1c", "dfa53a", "ffdf7e"]
PAPER = ["8f7548", "b89c68", "d3ba87", "e4d0a1", "eedfb8"]
INK = "4a3520"

# outline, frame dark / middle / light, sky from top to bottom, halo, hills far / near
TIERS = {
    "rare": ("10182e", "2c4678", "4a70b4", "8db4ea", ["15233f", "1f3a63", "31598c", "5487b8"], "7fb2dd",
             "1b3355", "11213b"),
    "very_rare": ("1c0a2c", "511f7c", "8238b8", "c583f0", ["1e0f3c", "38195f", "5b2a8b", "8f4bb9"], "c489ee",
                  "331553", "200c38"),
    "insane": ("34061f", "8f1c5c", "d53a8f", "ff9ed2", ["3b0b2e", "701743", "b22e58", "ee6c66"], "ffb59a",
               "5c1238", "380a25"),
    "holo": ("3a2208", "b0761c", "f0b93c", "fff3b8", ["12294d", "1c4f78", "2d8a9c", "7ad2b8"], "d8fff0",
             "174062", "0f2a47"),
}
PIPS = {"rare": 1, "very_rare": 2, "insane": 3, "holo": 4}
METALS = {"iron": ("3a3f48", "9aa3b0", "f2f5f8"), "gold": ("5c3510", "e8a92c", "fff0a0"),
          "diamond": ("0c4a55", "36c5d0", "d2fffb")}


def rgb(color):
    return tuple(int(color[i:i + 2], 16) for i in (0, 2, 4))


class Canvas:
    def __init__(self, width, height):
        self.w, self.h = width, height
        self.p = np.zeros((height, width, 4), np.uint8)

    def dot(self, x, y, color, alpha=255):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.p[y, x] = (*rgb(color), alpha)

    def rect(self, x, y, w, h, color):
        self.p[max(y, 0):y + h, max(x, 0):x + w] = (*rgb(color), 255)

    def outline(self, x, y, w, h, top_left, bottom_right=None):
        self.rect(x, y, w, 1, top_left)
        self.rect(x, y, 1, h, top_left)
        self.rect(x, y + h - 1, w, 1, bottom_right or top_left)
        self.rect(x + w - 1, y, 1, h, bottom_right or top_left)

    def shade(self, x, y, amount):
        """Darker below 0, lighter above. From -1 to 1."""
        if 0 <= x < self.w and 0 <= y < self.h:
            c = self.p[y, x, :3].astype(float)
            c = c * (1 + amount) if amount < 0 else c + (255 - c) * amount
            self.p[y, x, :3] = c.round()

    def clear(self, x, y):
        self.p[y, x] = 0

    def cut_corners(self, size):
        for i in range(size):
            for j in range(size - i):
                for x, y in ((i, j), (self.w - 1 - i, j), (i, self.h - 1 - j), (self.w - 1 - i, self.h - 1 - j)):
                    self.clear(x, y)

    def diamond(self, cx, cy, r, dark, middle, light):
        for dy in range(-r, r + 1):
            for dx in range(-r, r + 1):
                d = abs(dx) + abs(dy)
                if d <= r:
                    self.dot(cx + dx, cy + dy, dark if d == r and r > 1 else light if dx + dy < 0 else middle)

    def save(self, name, nine_slice=None):
        file = OUT / (name + ".png")
        file.parent.mkdir(parents=True, exist_ok=True)
        Image.fromarray(self.p).save(file, optimize=True)
        if nine_slice:
            scaling = {"type": "nine_slice", "width": self.w, "height": self.h, "border": nine_slice}
            Path(str(file) + ".mcmeta").write_text(json.dumps({"gui": {"scaling": scaling}}, indent=2) + "\n")


def scene(c, x0, y0, w, h, tier):
    """Night sky with a halo behind the item, rays for the better tiers, and hills."""
    _, _, _, _, sky, halo, far, near = TIERS[tier]
    cx, cy = x0 + (w - 1) / 2, y0 + (h - 1) * 0.48
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            t = (y - y0) / h * (len(sky) - 1) + (BAYER[y % 4, x % 4] - 0.5) * 0.7
            c.dot(x, y, sky[int(np.clip(round(t), 0, len(sky) - 1))])
            distance = math.hypot(x - cx, y - cy)
            if PIPS[tier] >= 3:
                angle = math.atan2(y - cy, x - cx)
                if math.sin(angle * 8 + 0.4) > 0.25:
                    c.shade(x, y, 0.13)
            radius = w * 0.44
            if abs(distance - radius) < 0.6:
                c.p[y, x, :3] = (c.p[y, x, :3] * 0.55 + np.array(rgb(halo)) * 0.45).round()
            elif distance < radius:
                c.shade(x, y, 0.08 + 0.14 * (1 - distance / radius) * (1 if BAYER[y % 4, x % 4] < 0.6 else 0.4))
    random = np.random.default_rng(7)
    for _ in range(w * h // (95 if w < 50 else 170)):
        x, y = x0 + int(random.integers(1, w - 1)), y0 + int(random.integers(1, max(2, h // 2)))
        c.shade(x, y, 0.75)
        if w > 50 and random.random() < 0.3:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                c.shade(x + dx, y + dy, 0.3)
    for color, height, wave, phase in ((far, 0.20, 0.11, 0.5), (near, 0.10, 0.17, 2.4)):
        for x in range(w):
            top = h * height + math.sin(x * wave * 34 / w * 1.9 + phase) * h * 0.045
            for y in range(int(round(top))):
                c.dot(x0 + x, y0 + h - 1 - y, color)


def frame(c, border, plate, tier, inside):
    """The frame of a card. inside(x, y, w, h) fills the picture. Returns where the plate is."""
    dark_line, dark, middle, light = TIERS[tier][:4]
    c.rect(0, 0, c.w, c.h, dark_line)
    for i in range(1, border):
        first, last = i == 1, i == border - 1
        c.outline(i, i, c.w - 2 * i, c.h - 2 * i, light if first else dark if last and border > 3 else middle,
                  dark if first or (last and border > 3) else middle)
    x, y, w = border, border, c.w - 2 * border
    h = c.h - 2 * border - plate - 1
    inside(x, y, w, h)
    for i in range(w):
        c.shade(x + i, y, -0.35)
    for i in range(h):
        c.shade(x, y + i, -0.35)
    c.rect(x, y + h, w, 1, middle)
    c.rect(x, y + h + 1, w, plate, "17121c")
    c.rect(x, y + h + 1, w, 1, "2a2233")
    return x, y + h + 1, w


def pips(c, cx, y, tier, big):
    count = PIPS[tier]
    gap = 6 if big else 5
    start = cx - gap * 3 // 2
    for i in range(4):
        x = start + i * gap
        on = i < count
        _, dark, middle, light = TIERS[tier][:4]
        for dx, dy in ((0, -1), (-1, 0), (0, 0), (1, 0), (0, 1)):
            c.dot(x + dx, y + dy, (light if dx + dy < 0 else middle) if on else "3a3344")


def ornaments(c, tier, big):
    dark_line, dark, middle, light = TIERS[tier][:4]
    size = 7 if big else 4
    if PIPS[tier] >= 2:
        for right in (False, True):
            for bottom in (False, True):
                for i in range(size):
                    for j in range(size - i):
                        x, y = (c.w - 2 - i if right else 1 + i), (c.h - 2 - j if bottom else 1 + j)
                        c.dot(x, y, light if i + j < size - 2 else middle if i + j < size - 1 else dark_line)
    if PIPS[tier] >= 3:
        r = 4 if big else 2
        c.diamond(c.w // 2, r - (0 if big else 0), r, dark_line, middle, "ffffff" if tier == "holo" else light)
        if c.w % 2 == 0:
            c.diamond(c.w // 2 - 1, r, r, dark_line, middle, "ffffff" if tier == "holo" else light)


def card(width, height, big, tier, marked=False):
    c = Canvas(width, height)
    border, plate = (5, 15) if big else (3, 7)

    def paper(x, y, w, h):
        for j in range(y, y + h):
            for i in range(x, x + w):
                c.dot(i, j, PAPER[2] if (i * 7 + j * 13) % 29 else PAPER[1])
        for i in range(-h, w, 8 if big else 6):
            for j in range(h):
                if x <= x + i + j < x + w and j % 3:
                    c.dot(x + i + j, y + j, PAPER[1])

    x, y, w = frame(c, border, plate, tier, paper if marked else lambda *a: scene(c, *a, tier))
    if not marked:
        ornaments(c, tier, big)
    if not big:
        pips(c, x + w // 2, y + 4, tier, big)
    c.cut_corners(2 if big else 1)
    return c


def missing(width, height, big):
    c = Canvas(width, height)
    border, plate = (5, 15) if big else (3, 7)
    c.rect(0, 0, width, height, PAPER[0])
    c.rect(1, 1, width - 2, height - 2, PAPER[1])
    c.outline(border - 1, border - 1, width - 2 * border + 2, height - 2 * border + 2, PAPER[0], PAPER[2])
    c.rect(border, border, width - 2 * border, height - 2 * border, "cbb17d")
    for y in range(border, height - border):
        for x in range(border, width - border):
            if (x + y) % 4 == 0 and (x - y) % 4 == 0:
                c.dot(x, y, "bfa471")
    c.rect(border, height - border - plate - 1, width - 2 * border, 1, PAPER[0])
    c.cut_corners(2 if big else 1)
    return c


def back(width, height, big):
    c = Canvas(width, height)
    c.rect(0, 0, width, height, LEATHER[0])
    c.outline(1, 1, width - 2, height - 2, LEATHER[4], LEATHER[1])
    for y in range(2, height - 2):
        for x in range(2, width - 2):
            weave = (x + y) % 6 == 0 or (x - y) % 6 == 0
            c.dot(x, y, LEATHER[3] if weave else LEATHER[2])
    inset = 5 if big else 3
    c.outline(inset, inset, width - 2 * inset, height - 2 * inset, GOLD[2], GOLD[1])
    cx, cy, r = width // 2, height // 2, 15 if big else 8
    for shift in (-1, 0):
        c.diamond(cx + shift, cy, r + 2, LEATHER[0], LEATHER[1], LEATHER[1])
    for shift in (-1, 0):
        c.diamond(cx + shift, cy, r, GOLD[0], GOLD[1], GOLD[2])
    for shift in (-1, 0):
        c.diamond(cx + shift, cy, r // 2, GOLD[0], "3bb8c4", "c9fff6")
    k = 6 if big else 3
    for x in (inset, width - inset - k):
        for y in (inset, height - inset - k):
            c.rect(x, y, k, k, GOLD[1])
            c.rect(x + 1, y + 1, k - 2, k - 2, GOLD[3])
    c.cut_corners(2 if big else 1)
    return c


def corners(width, height, big, metal):
    """Better frames for duplicates, laid over the card."""
    c = Canvas(width, height)
    dark, middle, light = METALS[metal]
    length, thick = (17, 5) if big else (9, 3)
    for y in range(length):
        for x in range(length):
            if (x < thick or y < thick) and x + y < length + thick - 2:
                edge = x == thick - 1 and y >= thick - 1 or y == thick - 1 and x >= thick - 1 \
                    or x + y >= length + thick - 3
                color = dark if edge else light if x == 0 or y == 0 else middle
                if x + y < (2 if big else 1):
                    continue
                for px, py in ((x, y), (width - 1 - x, y), (x, height - 1 - y), (width - 1 - x, height - 1 - y)):
                    c.dot(px, py, color)
    stud = 2 if big else 1
    if big:
        for px, py in ((stud, stud), (width - 1 - stud, stud), (stud, height - 1 - stud),
                       (width - 1 - stud, height - 1 - stud)):
            c.rect(px, py, 2 if px < width / 2 else -0 or 1, 1, dark)
    return c


def cover(complete):
    w, h, gutter = 304, 200, 187
    c = Canvas(w, h)
    c.rect(0, 0, w, h, LEATHER[0])
    c.rect(1, 1, w - 2, h - 2, LEATHER[2])
    c.outline(1, 1, w - 2, h - 2, LEATHER[4], LEATHER[1])
    random = np.random.default_rng(3)
    for _ in range(500):
        x, y = int(random.integers(2, w - 2)), int(random.integers(2, h - 2))
        c.shade(x, y, -0.12)
    trim = GOLD[3] if complete else GOLD[2]
    c.outline(3, 3, w - 6, h - 6, trim, GOLD[2] if complete else GOLD[1])
    if complete:
        c.outline(2, 2, w - 4, h - 4, GOLD[2], GOLD[1])
    # The edges of the pages below look out a little.
    c.rect(5, 5, w - 10, h - 9, PAPER[0])
    c.rect(6, 5, w - 12, h - 10, PAPER[1])
    c.rect(6, 5, w - 12, h - 12, PAPER[3])
    for y in range(5, h - 7):
        for x in range(6, w - 6):
            distance = x - gutter
            shadow = max(0, 1 - abs(distance) / (13 if distance < 0 else 10)) ** 1.6 * 1.9
            border = min(x - 6, w - 7 - x, y - 5, h - 8 - y)
            shadow += max(0, 1 - border / 5) * 0.45
            level = 3 - shadow + (BAYER[y % 4, x % 4] - 0.5) * 0.75
            c.dot(x, y, PAPER[int(np.clip(round(level), 0, 3))])
    for _ in range(170):
        x, y = int(random.integers(9, w - 9)), int(random.integers(8, h - 10))
        c.shade(x, y, -0.07)
    c.rect(gutter, 5, 1, h - 12, PAPER[0])
    # Golden fittings on the corners of the cover.
    size = 13 if complete else 9
    for i in range(size):
        for j in range(size - i):
            edge = i + j == size - 1
            for x, y in ((i, j), (w - 1 - i, j), (i, h - 1 - j), (w - 1 - i, h - 1 - j)):
                c.dot(x, y, GOLD[0] if edge or i == 0 or j == 0 else GOLD[3] if i == 1 or j == 1 else GOLD[2])
    c.cut_corners(2)
    return c


def tab(selected):
    c = Canvas(28, 32)
    top = 0 if selected else 3
    c.rect(0, top, 28, 32 - top, LEATHER[0])
    if selected:
        c.rect(1, top + 1, 26, 31, LEATHER[2])
        c.outline(1, top + 1, 26, 40, LEATHER[4], LEATHER[1])
        c.rect(3, top + 3, 22, 29, PAPER[3])
        c.outline(3, top + 3, 22, 40, GOLD[2], GOLD[1])
        c.rect(26, top + 2, 1, 30, LEATHER[1])
        c.rect(0, 28, 28, 4, LEATHER[2])
        c.rect(3, 27, 22, 5, PAPER[3])
        c.rect(3, 27, 1, 5, GOLD[2])
        c.rect(24, 27, 1, 5, GOLD[1])
    else:
        c.rect(1, top + 1, 26, 31, LEATHER[1])
        c.outline(1, top + 1, 26, 40, LEATHER[3], LEATHER[1])
        c.rect(3, top + 3, 22, 29, LEATHER[2])
        c.outline(3, top + 3, 22, 40, LEATHER[0], LEATHER[1])
    c.clear(0, top)
    c.clear(27, top)
    return c


def button(state):
    c = Canvas(20, 14)
    base, light, dark = {"normal": (LEATHER[2], LEATHER[4], LEATHER[1]),
                         "highlighted": (LEATHER[3], GOLD[3], GOLD[1]),
                         "on": ("8a5a16", GOLD[3], GOLD[0])}[state]
    c.rect(0, 0, 20, 14, LEATHER[0])
    c.rect(1, 1, 18, 12, base)
    c.outline(1, 1, 18, 12, light, dark)
    c.cut_corners(1)
    return c


def field(focused):
    c = Canvas(20, 14)
    c.rect(0, 0, 20, 14, PAPER[4] if focused else "dcc692")
    c.outline(0, 0, 20, 14, LEATHER[1] if focused else PAPER[0], LEATHER[2] if focused else PAPER[1])
    c.cut_corners(1)
    return c


def arrow(forward, highlighted):
    c = button("highlighted" if highlighted else "normal")
    c.p = np.concatenate([c.p[:, :7], c.p[:, -7:]], axis=1)
    c.w = 14
    for i in range(4):
        for y in range(7 - i, 7 + i):
            x = 8 - i if forward else 5 + i
            c.dot(x + (0 if forward else 0), y, GOLD[3])
    return c


def main():
    for size, width, height, big in (("small", 38, 47, False), ("large", 72, 96, True)):
        for tier in TIERS:
            card(width, height, big, tier).save(f"card/{size}_{tier}")
            card(width, height, big, tier, marked=True).save(f"card/{size}_{tier}_marked")
        missing(width, height, big).save(f"card/{size}_missing")
        back(width, height, big).save(f"card/{size}_back")
        for metal in METALS:
            corners(width, height, big, metal).save(f"card/{size}_{metal}")
    cover(False).save("book/cover")
    cover(True).save("book/cover_complete")
    tab(False).save("book/tab")
    tab(True).save("book/tab_selected")
    for state in ("normal", "highlighted", "on"):
        button(state).save("book/button" + ("" if state == "normal" else "_" + state), 3)
    field(False).save("book/field", 3)
    field(True).save("book/field_focused", 3)
    for name, forward in (("previous", False), ("next", True)):
        arrow(forward, False).save(f"book/{name}")
        arrow(forward, True).save(f"book/{name}_highlighted")


if __name__ == "__main__":
    main()
