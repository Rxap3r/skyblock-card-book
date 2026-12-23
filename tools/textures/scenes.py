"""The pictures behind the items: one landscape for each kind of page, in the colours of each tier.

This file has the Slayer bosses, places.py all others. A new scene is one function and an entry in SCENES.
Which page uses it is chosen in CardScenes.java.
"""
import math

from . import places
from .canvas import Canvas, dither, mix, ramp
from .scene import Scene


def graveyard(s):
    s.clouds()
    s.hills("far", .29, (.05, 6, 1), (.03, 13, 0))
    # A crypt with a cross on its roof.
    k, x, y = max(1, round(s.k)), s.x(.70), s.y(.64)
    s.rect(x, y, 13 * k, 9 * k, s.c["mid"])
    for i in range(7 * k):
        s.rect(x - k + i, y - i * .7, 15 * k - 2 * i, 1.5, s.c["mid"])
    s.rect(x + 5 * k, y + 3 * k, 3 * k, 6 * k, s.c["mist"], .7)
    s.rect(x + 6 * k, y - 8 * k, k, 4 * k, s.c["mid"])
    s.rect(x + 5 * k, y - 7 * k, 3 * k, k, s.c["mid"])
    s.hills("mid", .19, (.035, 5, 3.6))
    s.branch(s.x(.10), s.y(.90), -1.42, s.y(.5), 3.2 * s.k)
    for left, top, width, height in ((.24, .80, 8, 11), (.80, .82, 9, 10)):
        x, y, w, h = s.x(left), s.y(top), width * s.k, height * s.k
        s.rect(x + 1, y, w - 2, 1, s.c["near"])
        s.rect(x, y + 1, w, h, s.c["near"])
        s.rect(x + 1, y + 1, 1, h - 1, s.c["far"], .8)
        if w > 6:
            s.rect(x + 3, y + 3, w - 5, 1, s.c["far"], .6)
            s.rect(x + 3, y + 5, w - 6, 1, s.c["far"], .6)
    s.rect(s.x(.65), s.y(.77), 2 * s.k, 10 * s.k, s.c["near"])
    s.rect(s.x(.65) - 2 * s.k, s.y(.80), 6 * s.k, 2 * s.k, s.c["near"])
    s.hills("near", .10, (.025, 8, .8), tufts=True)
    s.mist()
    s.sparks()


def spider_den(s):
    s.peaks("far", ((0, .42), (.08, .50), (.15, .33), (.27, .28), (.5, .2), (.68, .26), (.8, .45), (.87, .38), (.95, .56), (1, .5)))
    s.peaks("mid", ((0, .30), (.1, .36), (.2, .2), (.42, .13), (.62, .17), (.78, .23), (.9, .36), (1, .31)))
    # Webs in the upper corners.
    for corner, turn in ((0, 1), (s.w - 1, -1)):
        reach = s.w * .46
        ends = [(corner + turn * reach * math.cos(a), reach * math.sin(a)) for a in (.03, .42, .8, 1.18, 1.54)]
        for x, y in ends:
            s.line(corner, 0, x, y, s.c["mist"], alpha=.55)
        for ring in (.35, .6, .85):
            for (x0, y0), (x1, y1) in zip(ends, ends[1:]):
                a, b = (corner + (x0 - corner) * ring, y0 * ring), (corner + (x1 - corner) * ring, y1 * ring)
                sag = (corner + ((a[0] + b[0]) / 2 - corner) * .9, (a[1] + b[1]) / 2 * .9)
                s.line(*a, *sag, s.c["mist"], alpha=.45)
                s.line(*sag, *b, s.c["mist"], alpha=.45)
    # A spider on its thread.
    x, y, k = s.x(.88), s.y(.60), max(1, s.k)
    s.line(x, 0, x, y, s.c["mist"], alpha=.6)
    s.rect(x - 2 * k, y, 5 * k, 4 * k, s.c["near"])
    s.rect(x - k, y + 4 * k, 3 * k, 2 * k, s.c["near"])
    for side in (-1, 1):
        for leg in range(3):
            s.line(x + side * 2 * k, y + (1 + leg) * k, x + side * 5 * k, y + (leg * 3 - 2) * k, s.c["near"])
    s.dot(x - k, y + 5 * k, s.c["moon"][1])
    s.dot(x + k, y + 5 * k, s.c["moon"][1])
    s.hills("near", .11, (.03, 9, 2), tufts=True)
    # Eggs wrapped in silk.
    for left, top, size in ((.14, .85, 6), (.24, .89, 4), (.70, .88, 5)):
        r, cx, cy = max(1.6, size * s.k), s.x(left), s.y(top)
        for j in range(int(-r * 1.2), int(r * 1.2) + 1):
            for i in range(int(-r), int(r) + 1):
                if (i / r) ** 2 + (j / r / 1.2) ** 2 <= 1:
                    s.dot(cx + i, cy + j, mix([s.c["moon"][1], s.c["mist"], s.c["far"]], .5 + (i + j) / r / 3), .95)
    s.mist((.84, .93))
    s.sparks()


def wolf_forest(s):
    s.peaks("far", ((0, .30), (.16, .49), (.3, .30), (.42, .24), (.6, .29), (.8, .53), (.93, .36), (1, .42)), s.c["moon"][1])
    s.hills("mid", .21, (.03, 7, 1))
    for x, foot, height in ((.05, .84, .42), (.19, .85, .30), (.95, .84, .46), (.83, .86, .28)):
        s.pine(s.x(x), s.y(foot), s.y(height), s.c["mid"], s.c["mist"])
    s.hills("near", .13, (.03, 6, 2.6))
    # A howling wolf on a rock.
    k = max(.45, s.k)
    rock = s.x(.68), s.y(.87)
    s.triangle(rock[0], rock[1] - 7 * k, 34 * k, 12 * k, s.c["near"])
    x, y = rock[0] - 6 * k, rock[1] - 14 * k
    near = s.c["near"]
    s.rect(x, y, 10 * k, 4.5 * k, near)
    for leg in (0, 2, 7, 9):
        s.rect(x + leg * k, y + 4 * k, max(1, 1.4 * k), 5 * k, near)
    s.line(x + 9 * k, y + k, x + 13 * k, y - 5 * k, near, 3 * k)
    s.line(x + 13 * k, y - 5 * k, x + 16 * k, y - 9 * k, near, 2 * k)
    s.line(x + 12 * k, y - 5 * k, x + 10 * k, y - 7 * k, near, 1.4 * k)
    s.line(x, y + k, x - 4 * k, y + 4 * k, near, 1.6 * k)
    for x in range(s.w):
        s.dot(x, s.h - 1 - int(s.h * (.13 + .03 * math.sin(x / s.w * 6 + 2.6))), s.c["moon"][1], .7)
    s.mist((.93,))
    s.sparks("ffffff", 90, .05)


def the_end(s):
    # Islands float in the void: no ground at the bottom, only darkness.
    for y in range(int(s.y(.55)), s.h):
        for x in range(s.w):
            s.dot(x, y, s.c["near"], min(.9, (y / s.h - .55) * 2.6 + dither(x, y) * .15))
    def island(cx, y, width, depth, color):
        for i in range(int(width)):
            at = i / width * 2 - 1
            hang = depth * (1 - at * at) * (.75 + .25 * math.sin(i * 1.9)) + 1
            s.rect(cx - width / 2 + i, y, 1, hang, color)
            s.dot(cx - width / 2 + i, y, s.c["mist"], .55)

    island(s.x(.86), s.y(.60), s.w * .24, s.h * .06, s.c["far"])
    island(s.x(.10), s.y(.68), s.w * .26, s.h * .07, s.c["far"])
    for x, top, width in ((.24, .53, 7), (.74, .47, 8), (.60, .66, 5)):
        w = max(2, width * s.k)
        s.rect(s.x(x), s.y(top), w, s.y(.84 - top), s.c["mid"])
        s.rect(s.x(x), s.y(top), max(1, s.k), s.y(.84 - top), s.c["far"])
        cx, cy, r = s.x(x) + w / 2, s.y(top) - 4 * s.k, max(1, round(3 * s.k))
        s.gem(int(cx), int(cy), r, s.c["near"], s.c["mist"], s.c["moon"][0], "ffffff")
        for ray in range(int(s.h * .1)):
            s.dot(cx, cy - r - ray, s.c["moon"][0], .5 * (1 - ray / (s.h * .1)))
    island(s.x(.5), s.y(.82), s.w * .86, s.h * .15, s.c["near"])
    # Chorus plants.
    for x, height in ((.17, .16), (.86, .20)):
        cx, foot, t = s.x(x), s.y(.82), max(1, 2 * s.k)
        s.rect(cx, foot - s.y(height), t, s.y(height), s.c["near"])
        for side, at, up in ((-1, .45, .30), (1, .65, .25)):
            y = foot - s.y(height) * at
            s.rect(min(cx, cx + side * 5 * s.k), y, 5 * s.k + t, t, s.c["near"])
            s.rect(cx + side * 5 * s.k, y - s.y(height) * up, t, s.y(height) * up, s.c["near"])
            s.rect(cx + side * 5 * s.k - s.k, y - s.y(height) * up - 2 * s.k, t + 2 * s.k, t + s.k, s.c["mist"])
        s.rect(cx - s.k, foot - s.y(height) - 2 * s.k, t + 2 * s.k, t + s.k, s.c["mist"])
    s.sparks(amount=110, top=.2)


def nether(s):
    s.clouds()
    # A fortress on arches.
    y, k = s.y(.57), max(1, s.k)
    s.rect(0, y, s.w, 5 * k, s.c["far"])
    for x in range(0, s.w, max(3, int(5 * k))):
        s.rect(x, y - 2 * k, 3 * k, 2 * k, s.c["far"])
    span = s.w / 4
    for i in range(5):
        s.rect(i * span - 3 * k, y, 6 * k, s.h * .3, s.c["far"])
    for i in range(4):
        for x in range(int(span)):
            arch = 1 - (x / span * 2 - 1) ** 2
            s.rect(i * span + x, y + 5 * k, 1, 6 * k * (1 - arch) ** .8, s.c["far"])
    s.rect(s.x(.74), s.y(.42), 14 * k, s.y(.16), s.c["far"])
    s.triangle(s.x(.74) + 7 * k, s.y(.42) - 7 * k, 18 * k, 7 * k, s.c["far"])
    s.rect(s.x(.74) + 6 * k, s.y(.47), 2 * k, 5 * k, s.c["moon"][1])
    # The lake of lava with its glow.
    lake = int(s.h * .80)
    for y in range(lake, s.h):
        for x in range(s.w):
            wave = .5 + .5 * math.sin(x * .33 + y * 1.9) * math.sin(x * .11 - y * .7)
            s.dot(x, y, ramp([s.c["mid"], s.c["sky"][2], s.c["sky"][3], s.c["sky"][4]], wave * 1.1 - (y - lake) / s.h * 1.5 + .12))
    s.rect(0, lake, s.w, 1, s.c["moon"][1], .8)
    for x, width in ((.13, 4), (.93, 3)):
        for i in range(max(1, int(width * s.k))):
            s.rect(s.x(x) + i, 0, 1, lake, s.c["sky"][4] if i % 3 == 1 else s.c["sky"][3], .85)
    s.peaks("near", ((0, .26), (.10, .23), (.2, .09), (.34, .03), (.62, .02), (.76, .08), (.9, .21), (1, .27)))
    for x, height in ((.05, .10), (.95, .09)):
        s.triangle(s.x(x), s.y(.75 - height), 7 * k, s.y(height + .02), s.c["near"])
    s.mist((.79,))
    s.sparks(s.c["moon"][1], 110, .15)


def rift_castle(s):
    s.clouds()
    s.hills("far", .27, (.05, 7, 2), (.02, 15, 0))
    k = max(.55, s.k * .95)
    base = s.y(.80)
    # Towers with pointed roofs, on both sides of the item.
    for x, top, width, color in ((.17, .44, 9, "mid"), (.30, .60, 7, "mid"), (.80, .38, 10, "mid"), (.93, .55, 8, "mid"), (.67, .62, 7, "mid")):
        cx, w = s.x(x), width * k
        s.rect(cx - w / 2, s.y(top), w, base - s.y(top), s.c[color])
        s.rect(cx - w / 2 - k, s.y(top), w + 2 * k, 2 * k, s.c[color])
        s.triangle(cx, s.y(top) - 13 * k, w + 3 * k, 13 * k, s.c[color])
        s.rect(cx, s.y(top) - 16 * k, 1, 4 * k, s.c[color])
        s.rect(cx - k / 2, s.y(top) + 6 * k, max(1, 1.5 * k), max(1, 3 * k), s.c["moon"][1], .95)
    s.rect(s.x(.1), s.y(.72), s.w * .85, base - s.y(.72) + 2, s.c["mid"])
    for x in range(int(s.x(.1)), int(s.x(.95)), max(3, int(5 * k))):
        s.rect(x, s.y(.72) - 2 * k, 3 * k, 2 * k, s.c["mid"])
    s.triangle(s.x(.5), s.y(.75), 7 * k, 4 * k, s.c["moon"][0], .9)
    s.rect(s.x(.5) - 3 * k, s.y(.75) + 4 * k, 6 * k, 6 * k, s.c["moon"][0], .9)
    s.hills("near", .13, (.03, 6, .5), tufts=True)
    for x, y, size in ((.14, .17, 1), (.86, .13, 1.3), (.73, .24, .8), (.28, .08, .7)):
        cx, cy, r = s.x(x), s.y(y), size * max(.6, s.k)
        for side in (-1, 1):
            s.line(cx, cy + r, cx + side * 3 * r, cy - r, s.c["near"], 1.6 * r)
            s.line(cx + side * 3 * r, cy - r, cx + side * 6 * r, cy + r, s.c["near"], 1.2 * r)
    s.mist((.83, .91))
    s.sparks()


def hills(s):
    """For new pages, until they have a scene of their own."""
    s.clouds()
    s.peaks("far", ((0, .30), (.2, .44), (.38, .25), (.6, .22), (.82, .46), (1, .30)))
    s.hills("mid", .22, (.04, 6, .5))
    for x, foot, height in ((.08, .85, .26), (.2, .84, .17), (.9, .84, .28), (.78, .86, .16)):
        s.pine(s.x(x), s.y(foot), s.y(height), s.c["mid"])
    s.hills("near", .12, (.03, 7, 2.4), tufts=True)
    s.mist()
    s.sparks()


def paper(width, height):
    """Behind cards that were marked by hand."""
    s = Canvas(width, height)
    for y in range(height):
        for x in range(width):
            edge = min(x, y, width - 1 - x, height - 1 - y)
            stripe = .1 if (x + y) % (10 if width > 50 else 7) == 0 and y % 3 else 0
            s.dot(x, y, ramp(["e9d29f", "d9ba82", "bd9860"], stripe * 2 + max(0, .5 - edge / 14) + dither(x, y) * .25))
    return s


SCENES = {scene.__name__: scene for scene in (
    graveyard, spider_den, wolf_forest, the_end, nether, rift_castle, hills, *places.OUTDOORS, *places.INDOORS)}


def draw(name, width, height, tier):
    s = Scene(width, height, tier)
    s.sky(SCENES[name] in places.INDOORS)
    SCENES[name](s)
    # The frame throws a shadow on the picture.
    for x in range(width):
        s.dot(x, 0, "000000", .45)
        s.dot(x, 1, "000000", .2)
    for y in range(height):
        s.dot(0, y, "000000", .4)
        s.dot(width - 1, y, "000000", .25)
    return s
