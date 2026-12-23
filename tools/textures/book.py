"""The open book with its tabs, buttons and small signs. The places are the same as in BookLayout.java."""
import math

import numpy as np

from .canvas import Canvas, GOLD, INK, LEATHER, PAPER, dither, ramp

# The picture is larger than the book, for its shadow and its corners.
WIDTH, HEIGHT = 480, 250
X, Y, W, H = 10, 6, 460, 238
PAGE_X, PAGE_Y, PAGE_W, PAGE_H = X + 9, Y + 7, W - 18, H - 17
SPINE = X + W // 2
CARD_X, CARD_Y = 350, 93


def cover(complete):
    c = Canvas(WIDTH, HEIGHT)
    for d in range(9):
        c.box(X - d, Y + 4 - d // 2, W + 2 * d, H - 4 + d, "000000", .3 * (1 - d / 9))
    for y in range(H):
        for x in range(W):
            grain = .06 * math.sin(x * 1.7 + y * 2.3) * math.sin(x * .6 - y * .9)
            c.dot(X + x, Y + y, ramp(LEATHER[4:0:-1], .35 + .35 * y / H + dither(x, y) * .1 + grain))
    c.box(X, Y, W, H, LEATHER[0])
    c.box(X + 1, Y + 1, W - 2, H - 2, LEATHER[5], shaded=LEATHER[1])
    if complete:
        for i, color in ((2, GOLD[2]), (3, GOLD[4]), (4, GOLD[3])):
            c.box(X + i, Y + i, W - 2 * i, H - 2 * i, color, shaded=GOLD[2])
    c.box(X + 4, Y + 4, W - 8, H - 8, GOLD[3] if complete else GOLD[2], shaded=GOLD[1])
    c.box(X + 5, Y + 5, W - 10, H - 10, LEATHER[0], .6)
    for x in range(-9, 10):
        for y in (*range(8), *range(H - 8, H)):
            c.dot(SPINE + x, Y + y, ramp([LEATHER[1], LEATHER[3], LEATHER[4], LEATHER[3], LEATHER[1]], (x + 9) / 18))
    pages(c)
    fittings(c, complete)
    # The ribbon hangs out below.
    for y in range(Y + H - 10, Y + H + 4):
        for x in range(8):
            if not (y > Y + H and abs(x - 3.5) < y - Y - H - .5):
                c.dot(SPINE + 24 + x, y, ["5e1012", "a81e20", "d23a30", "d23a30", "c22c28", "a81e20", "8a1618", "5e1012"][x])
    return c


def pages(c):
    for k in range(5, 0, -1):
        c.rect(PAGE_X - k // 2, PAGE_Y + k, PAGE_W + 2 * (k // 2), PAGE_H, ["8a6a3e", "c8a870", "e2cb98", "b8965c", "ddc48e"][k - 1])
    for y in range(PAGE_H):
        for x in range(PAGE_W):
            from_spine = x - PAGE_W / 2
            d, edge = abs(from_spine), min(x, PAGE_W - 1 - x, y, PAGE_H - 1 - y)
            shadow = max(0, 1 - d / (26 if from_spine < 0 else 20)) ** 1.7 * .95 + max(0, 1 - edge / 7) * .2
            shadow -= .1 * math.sin(min(1, d / (PAGE_W / 2)) * math.pi)
            aged = max(0, .12 - edge / 90) * (.5 + .5 * math.sin(x * .31 + y * .17) * math.sin(x * .07 - y * .23))
            c.dot(PAGE_X + x, PAGE_Y + y, ramp(PAPER[::-1], max(0, (.26 + shadow + aged + dither(x, y) * .13) * .72)))
    random = np.random.default_rng(5)
    for _ in range(420):
        c.dot(PAGE_X + random.integers(4, PAGE_W - 4), PAGE_Y + random.integers(4, PAGE_H - 4), "a98350", .22)
    c.rect(SPINE, PAGE_Y, 1, PAGE_H, "4a3018", .9)
    # A warm light behind the large card.
    for y in range(PAGE_Y, PAGE_Y + PAGE_H):
        for x in range(SPINE + 8, PAGE_X + PAGE_W):
            glow = max(0, 1 - math.hypot(x - CARD_X, (y - CARD_Y) / 1.25) / 92)
            ray = .55 if math.sin(math.atan2(y - CARD_Y, x - CARD_X) * 12) > .2 else .25
            if dither(x, y) + .47 < glow * 1.25:
                c.dot(x, y, "f2a73a", ray * glow * 1.15)
    for i in range(6, 85):
        for side in (-1, 1):
            c.dot(CARD_X + side * i, 171, "8a6238", .9 * (1 - (i / 85) ** 2))
    c.gem(CARD_X, 171, 3, GOLD[1], GOLD[2], GOLD[3], GOLD[4])


def fittings(c, complete):
    length = 30 if complete else 24
    for right in (0, 1):
        for bottom in (0, 1):
            def dot(i, j, color):
                c.dot(X + W + 1 - i if right else X - 2 + i, Y + H + 1 - j if bottom else Y - 2 + j, color)

            for j in range(length):
                for i in range(length - j):
                    hole = (i - 15) ** 2 + (j - 15) ** 2
                    if hole < 64:
                        continue
                    d = i + j
                    dot(i, j, GOLD[0] if d >= length - 2 or i == 0 or j == 0 or hole < 84 else GOLD[4] if i == 1 or j == 1
                        else GOLD[3] if d + dither(i, j) * 6 < 9 else GOLD[2])
            c.gem(X + W - 5 if right else X + 4, Y + H - 5 if bottom else Y + 4, 3, GOLD[0], "b01c1c", "ff6a4a", "ffffff")


def tab(selected):
    """The selected one is higher and opens into the page."""
    c = Canvas(30, 34 if selected else 21)
    colors = ["f8ecc8", "ecd9a8", "dcc18a"] if selected else [LEATHER[4], LEATHER[3], LEATHER[2]]
    trim = GOLD[2] if selected else GOLD[1]
    c.rect(0, 0, 30, 32 if selected else 21, LEATHER[0])
    for y in range(1, c.h):
        for x in range(1, 29):
            shade = x / 60 + y / 95 + dither(x, y) * .12
            c.dot(x, y, ramp(colors, shade if not selected or y < 27 else shade * .4))
    c.rect(2, 2, 26, 1, trim)
    for x in (2, 27):
        c.rect(x, 2, 1, c.h - (5 if selected else 2), trim)
    c.clear_corners(0)
    c.p[0, 0] = c.p[0, 29] = 0
    return c


def button(state):
    c = Canvas(24, 15)
    colors = {"normal": LEATHER[4:1:-1], "highlighted": [LEATHER[5], LEATHER[4], LEATHER[3]],
              "on": [GOLD[2], "b0741f", GOLD[1]]}[state]
    c.rect(0, 0, 24, 15, LEATHER[0])
    for y in range(1, 14):
        for x in range(1, 23):
            c.dot(x, y, ramp(colors, y / 13 + dither(x, y) * .2))
    c.box(1, 1, 22, 13, GOLD[2] if state == "normal" else GOLD[4], shaded=GOLD[1] if state == "normal" else GOLD[2])
    c.clear_corners(1)
    return c


def field(focused):
    c = Canvas(24, 15)
    c.rect(0, 0, 24, 15, LEATHER[0])
    c.rect(1, 1, 22, 13, PAPER[6] if focused else PAPER[4])
    c.box(1, 1, 22, 13, GOLD[3] if focused else GOLD[1], shaded=GOLD[2] if focused else PAPER[6])
    c.clear_corners(1)
    return c


def page_corner(right, highlighted):
    """The corner of the paper that turns the page."""
    size = 20 if highlighted else 14
    c = Canvas(20, 20)
    for j in range(size):
        for i in range(size - j):
            d = i + j
            color = "a07c4a" if d == size - 1 else ["fffaea", "f3e3b9", "d9ba82"][min(2, (size - 1 - d) * 3 // size)]
            c.dot(19 - i if right else i, 19 - j, color)
    shift, arrow = (6, 4) if highlighted else (4, 3)
    for i in range(arrow):
        for y in range(-i, i + 1):
            x = shift - 2 + i
            c.dot(19 - x if right else x, 19 - shift + y, "c43a26" if highlighted else "9c2f20")
    return c


SIGN_COLORS = {"a": INK, "b": "c43a26", "c": "e8a83a", "d": "4a86b8"}
SIGNS = {
    "found": [".a...a.", "aaaaaaa", "abbbbba", "a.....a", "a.c.c.a", "a.....a", "aaaaaaa"],
    "drops": ["aaaa...", "acca...", "accaaaa", "aaaccca", "..accca", "..accca", "..aaaaa"],
    "odds": ["aaaaaaa", "a.....a", "a.b...a", "a..b..a", "a...b.a", "a.....a", "aaaaaaa"],
    "search": [".aaa...", "a...a..", "a...a..", "a...a..", ".aaa...", "....aa.", ".....aa"],
}


def sign(rows):
    c = Canvas(7, 7)
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != ".":
                c.dot(x, y, SIGN_COLORS[key])
    return c


def new_dot():
    c = Canvas(7, 7)
    c.gem(3, 3, 3, GOLD[0], GOLD[3], GOLD[4], "ffffff")
    return c
