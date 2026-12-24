"""The frames, backs and empty places of the cards. The sizes are the same as in CardStyle.java."""
import math

from .canvas import Canvas, GOLD, LEATHER, METAL, TIERS, dither, mix, ramp


class Size:
    def __init__(self, name, width, height, border, plate):
        self.name, self.w, self.h, self.border, self.plate = name, width, height, border, plate
        self.big = name == "large"
        self.picture = width - 2 * border, height - 2 * border - plate


SIZES = [Size("small", 42, 58, 3, 7), Size("large", 104, 146, 7, 28)]
GEMS = [None, ("5c1f9a", "b46cff", "f4dcff"), ("8c1010", "ff5a3a", "ffe6a0"), ("1a7f94", "5cf0e0", "ffffff")]
LEVELS = {"iron": ["1c2026", "5c6470", "9aa3b0", "cfd6de", "ffffff"], "gold": GOLD,
          "diamond": ["06323c", "14808e", "36c5d0", "8cf0f0", "ffffff"]}


def polished(colors, x, y, width, depth, border):
    """Light that runs over the metal at an angle."""
    base = [.62, .8, .5, .3, .18, .3, .5][min(6, depth * 7 // border)]
    gloss = .5 + .5 * math.sin((x + y * .55) / width * 7.5)
    return ramp(colors, base * .72 + gloss * .34 + dither(x, y) * .06)


def frame(size, tier, marked=False):
    """The number of lit gems is the level. Common and uncommon cards have none, their level is -1."""
    c, n, m, level = Canvas(size.w, size.h), size.border, METAL[tier], max(-1, TIERS.index(tier) - 2)
    for y in range(size.h):
        for x in range(size.w):
            depth = min(x, y, size.w - 1 - x, size.h - 1 - y)
            if depth < n:
                c.dot(x, y, m[0] if depth in (0, n - 1) else polished(m, x, y, size.w, depth, n))
            if size.big and depth == 1:
                c.dot(x, y, m[4] if x + y < size.w * .9 or x < n or y < n else m[1])
    top, width = size.h - n - size.plate, size.picture[0]
    if size.big:
        for y in range(size.plate):
            for x in range(width):
                c.dot(n + x, top + y, mix([m[1], "120c14", "0c080e"], y / size.plate + dither(x, y) * .12))
        c.rect(n, top - 1, width, 1, m[0])
        c.rect(n, top, width, 1, m[4])
        c.rect(n, top + 1, width, 1, m[2])
        for i in range(4):
            on = i <= level
            c.gem(size.w // 2 - 18 + i * 12, top + 23, 2, *([m[2], m[3], m[3], m[5]] if on else ["2c2430"] + ["18121a"] * 3))
    else:
        c.rect(n, top, width, size.plate, "0e0a10")
        c.rect(n, top, width, 1, m[3])
        for i in range(4):
            for dx, dy in ((0, -1), (-1, 0), (0, 0), (1, 0), (0, 1)):
                c.dot(size.w // 2 - 8 + i * 5 + dx, top + 4 + dy, (m[5] if dx + dy < 0 else m[3]) if i <= level else "342b38")
    if not marked:
        ornaments(c, size, tier, level)
    c.clear_corners(2 if size.big else 1)
    return c


def ornaments(c, size, tier, level):
    m = METAL[tier]
    length = 12 + 3 * level if size.big else 4 + level
    for right in (0, 1):
        for bottom in (0, 1):
            for j in range(length):
                for i in range(length - j):
                    d, edge = i + j, i == 0 or j == 0
                    if size.big:
                        color = m[0] if d == length - 1 or edge else m[4] if d == length - 2 or i == 1 or j == 1 \
                            else m[3] if d % 4 else m[2]
                    else:
                        color = m[0] if d == length - 1 or edge else m[4]
                    c.dot(c.w - 1 - i if right else i, c.h - 1 - j if bottom else j, color)
            if size.big:
                c.gem(c.w - 6 if right else 5, c.h - 6 if bottom else 5, 3, m[0], m[2], m[4], "ffffff")
    if level > 0:
        r = 4 + level if size.big else 2
        dark, middle, light = GEMS[level]
        for shift in (-1, 0):
            c.gem(c.w // 2 + shift, r if size.big else 2, r, m[0], dark, middle, light)
        if size.big:
            c.rect(c.w // 2 - 1, 1, 1, 2 * r - 1, middle, .5)


def level_corners(size, name):
    """Fittings for duplicates, laid over the frame."""
    c, m = Canvas(size.w, size.h), LEVELS[name]
    length, thick = (27, 8) if size.big else (12, 4)
    for j in range(length):
        for i in range(length):
            if i >= thick and j >= thick or i + j >= length + thick - 3:
                continue
            edge = i == 0 or j == 0 or i + j == length + thick - 4 or i == thick - 1 and j >= thick - 1 \
                or j == thick - 1 and i >= thick - 1
            shine = m[0] if edge else m[4] if i == 1 or j == 1 else m[3] if (i + j) % 7 < 3 else m[2]
            for x, y in ((i, j), (size.w - 1 - i, j), (i, size.h - 1 - j), (size.w - 1 - i, size.h - 1 - j)):
                c.dot(x, y, shine)
    if size.big:
        for x in (5, size.w - 6):
            for y in (5, size.h - 6):
                c.gem(x, y, 3, m[0], m[1], m[3], "ffffff")
    c.clear_corners(2 if size.big else 1)
    return c


def missing(size):
    """An empty place in the paper."""
    c = Canvas(size.w, size.h)
    # The large one hides the light on the page behind it.
    c.rect(0, 0, size.w, size.h, "ead3a2" if size.big else "dcc18a", 1 if size.big else .42)
    c.box(0, 0, size.w, size.h, "9a7543", .75)
    c.box(1, 1, size.w - 2, size.h - 2, "f8ecc8", .5)
    inner = 5 if size.big else 3
    c.box(inner, inner, size.w - 2 * inner, size.h - 2 * inner, "b08a54", .6)
    if size.big:
        c.box(inner + 2, inner + 2, size.w - 2 * inner - 4, size.h - 2 * inner - 4, "b08a54", .3)
        c.rect(14, size.h - size.border - size.plate, size.w - 28, 1, "9a7543", .6)
    c.clear_corners(1)
    return c


def back(size):
    c, w, h = Canvas(size.w, size.h), size.w, size.h
    cx, cy = w / 2 - .5, h / 2 - .5
    for y in range(h):
        for x in range(w):
            light = 1 - math.hypot((x - cx) / w, (y - cy) / h) * 1.25
            weave = (x + y) % 8 == 0 or (x - y) % 8 == 0
            c.dot(x, y, ramp(LEATHER[1:5], light * .8 + (.22 if weave else 0) + dither(x, y) * .18))
    c.box(0, 0, w, h, LEATHER[0])
    c.box(1, 1, w - 2, h - 2, LEATHER[5], shaded=LEATHER[1])
    inset = 5 if size.big else 3
    c.box(inset, inset, w - 2 * inset, h - 2 * inset, GOLD[3], shaded=GOLD[1])
    if size.big:
        c.box(inset + 1, inset + 1, w - 2 * inset - 2, h - 2 * inset - 2, GOLD[1], shaded=GOLD[0])
        c.box(inset + 5, inset + 5, w - 2 * inset - 10, h - 2 * inset - 10, GOLD[1], .8)
    r = 24 if size.big else 11
    for outer, colors in ((r + 2, [LEATHER[0]] * 4), (r, [GOLD[0], GOLD[1], GOLD[2], GOLD[3]]),
                          (r * 2 // 3, [GOLD[0], LEATHER[2], LEATHER[3], LEATHER[4]]),
                          (r * 5 // 12, [GOLD[0], "1a7f94", "5cf0e0", "ffffff"])):
        for x in (w // 2 - 1, w // 2):
            for y in (h // 2 - 1, h // 2):
                c.gem(x, y, outer, *colors)
    length = 17 if size.big else 6
    for right in (0, 1):
        for bottom in (0, 1):
            for j in range(length):
                for i in range(length - j):
                    color = GOLD[0] if i + j == length - 1 or i == 0 or j == 0 else GOLD[4] if i == 1 or j == 1 else GOLD[2]
                    c.dot(w - 1 - i if right else i, h - 1 - j if bottom else j, color)
            if size.big:
                c.gem(w - 6 if right else 5, h - 6 if bottom else 5, 3, GOLD[0], "b01c1c", "ff6a4a", "ffffff")
    c.clear_corners(2 if size.big else 1)
    return c
