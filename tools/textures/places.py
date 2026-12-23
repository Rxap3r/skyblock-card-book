"""The scenes for dungeons, Kuudra, fishing, mining and everything else outside of Slayer."""
import math

from .canvas import mix


def dungeon(s):
    """A hall of the Catacombs with pillars, torches and bones."""
    for y in range(0, s.h, max(4, int(8 * s.k))):
        s.rect(0, y, s.w, 1, s.c["far"], .35)
        for x in range(int(y * 1.7) % 9, s.w, max(7, int(14 * s.k))):
            s.rect(x, y, 1, max(4, 8 * s.k), s.c["far"], .3)
    s.hanging("near", .07, (.02, 7, 1))
    for x, width, color in ((.22, 7, "far"), (.72, 7, "far"), (.01, 13, "mid"), (.85, 13, "mid")):
        w = max(2, width * s.k)
        s.rect(s.x(x), 0, w, s.y(.86), s.c[color])
        s.rect(s.x(x), 0, max(1, 1.5 * s.k), s.y(.86), s.c["mist"], .25)
        for y in (.06, .80):
            s.rect(s.x(x) - 2 * s.k, s.y(y), w + 4 * s.k, 4 * s.k, s.c[color])
    for x in (.08, .92):
        cx, cy = s.x(x), s.y(.46)
        s.glow(cx, cy, 12 * s.k, .7)
        s.rect(cx - s.k, cy, max(1, 2 * s.k), 8 * s.k, s.c["near"])
        s.disc(cx, cy - 2 * s.k, 2 * s.k, 3 * s.k, s.c["sky"][4])
        s.dot(cx, cy - 2 * s.k, "ffffff")
    s.hills("near", .14, (.012, 9, 1))
    skull(s, s.x(.33), s.y(.85), 5 * s.k)
    skull(s, s.x(.66), s.y(.88), 4 * s.k)
    for x, y in ((.45, .92), (.55, .89), (.2, .92)):
        s.line(s.x(x), s.y(y), s.x(x) + 7 * s.k, s.y(y) - 2 * s.k, s.c["mist"], alpha=.8)
    s.mist((.84, .94))
    s.sparks()


def skull(s, cx, cy, r):
    r = max(1.6, r)
    s.disc(cx, cy, r, r * .85, s.c["mist"])
    s.rect(cx - r * .6, cy + r * .5, r * 1.3, r * .7, s.c["mist"])
    for side in (-1, 1):
        s.rect(cx + side * r * .45 - r * .2, cy - r * .1, max(1, r * .45), max(1, r * .45), s.c["near"])


def wither_arena(s):
    """The throne room of the Wither Lords, with a wither above the pillars."""
    for x, top in ((.02, .30), (.17, .48), (.76, .48), (.90, .30)):
        w = 8 * s.k
        s.rect(s.x(x), s.y(top), w, s.h, s.c["far" if top > .4 else "mid"])
        s.rect(s.x(x) - 2 * s.k, s.y(top), w + 4 * s.k, 3 * s.k, s.c["far" if top > .4 else "mid"])
        s.glow(s.x(x) + w / 2, s.y(top) - 3 * s.k, 7 * s.k, .8)
        s.disc(s.x(x) + w / 2, s.y(top) - 2 * s.k, 1.5 * s.k, 2.5 * s.k, s.c["sky"][4])
    k, near = max(.5, s.k), s.c["near"]
    # Three heads on wide shoulders look over the item.
    for x, y, size in ((.5, .125, 9), (.27, .18, 8), (.73, .18, 8)):
        w = size * k
        s.rect(s.x(x) - w / 2, s.y(y), w, w, near)
        for side in (-1, 1):
            s.rect(s.x(x) + side * 2.4 * k - k, s.y(y) + w * .4, max(1, 1.8 * k), max(1, 1.5 * k), s.c["moon"][1])
    s.rect(s.x(.27), s.y(.18) + 8 * k, s.w * .46, 3 * k, near)
    # Stairs to a throne.
    for step in range(5):
        s.rect(s.x(.14 + step * .055), s.y(.90 - step * .035), s.w * (.72 - step * .11), s.h, s.c["mid" if step % 2 else "near"])
    s.hills("near", .09, (.01, 7, 0))
    s.mist((.93,))
    s.sparks(s.c["moon"][1], 160)


def kuudra_hollow(s):
    """Kuudra's arms reach out of the lava."""
    s.peaks("far", ((0, .52), (.09, .60), (.2, .34), (.36, .25), (.64, .24), (.8, .36), (.92, .63), (1, .55)))
    s.water(s.y(.80), [s.c["mid"], s.c["sky"][2], s.c["sky"][3], s.c["sky"][4]])
    for foot, lean, height, thick in ((.13, -.05, .52, 8), (.30, -.10, .22, 5), (.72, .10, .26, 6), (.88, .06, .58, 9)):
        steps = int(s.h * height)
        for i in range(steps):
            at = i / steps
            x = s.x(foot + lean * math.sin(at * 5)) + (1 if lean > 0 else -1) * at ** 4 * -9 * s.k
            w = max(1.2, thick * s.k * (1 - at * .8))
            s.rect(x - w / 2, s.y(.86) - i, w, 1, s.c["near"])
            if i % max(3, int(6 * s.k)) < max(1, 2 * s.k) and w > 2:
                s.rect(x + (w / 2 - 2 * s.k if lean < 0 else -w / 2), s.y(.86) - i, max(1, 1.6 * s.k), 1, s.c["mist"], .9)
    # Its eye, half above the lava.
    s.disc(s.x(.5), s.y(.86), 13 * s.k, 9 * s.k, s.c["near"])
    s.disc(s.x(.5), s.y(.83), 6 * s.k, 4 * s.k, s.c["moon"][1])
    s.rect(s.x(.5) - s.k, s.y(.83) - 4 * s.k, max(1, 2 * s.k), 8 * s.k, s.c["near"])
    s.rect(0, s.y(.92), s.w, s.h, s.c["sky"][2])
    s.rect(0, s.y(.92), s.w, 1, s.c["sky"][4], .8)
    s.sparks(s.c["moon"][1], 100, .1)


def ocean(s):
    s.clouds()
    s.peaks("far", ((0, .33), (.1, .40), (.24, .30), (.4, .2), (.7, .2), (.85, .31), (1, .27)))
    s.water(s.y(.74), [s.c["near"], s.c["mid"], s.c["far"], s.c["sky"][3], s.c["mist"]])
    # A sailing boat.
    k, x, y = max(.5, s.k), s.x(.80), s.y(.77)
    for i in range(int(5 * k) + 1):
        s.rect(x - 11 * k + i, y + i, 22 * k - 2 * i, 1, s.c["near"])
    s.rect(x, y - 24 * k, max(1, k), 24 * k, s.c["near"])
    for i in range(int(19 * k)):
        s.rect(x + 2 * k, y - 22 * k + i, 1 + i * .5, 1, s.c["mist"], .95)
        s.rect(x - 1 - i * .38, y - 20 * k + i * .9, i * .38, 1, s.c["moon"][1], .9)
    # A fish jumps out of the water.
    fx, fy = s.x(.17), s.y(.68)
    s.disc(fx, fy, 6 * k, 3 * k, s.c["near"])
    for i in range(int(4 * k) + 1):
        s.rect(fx - 6 * k - i, fy + i * .4 - i, 1, 2 * i + 1, s.c["near"])
    s.dot(fx + 3 * k, fy - k, s.c["moon"][1])
    for dx, dy in ((-9, 9), (-4, 6), (3, 7), (7, 10), (-7, 5)):
        s.dot(fx + dx * k, fy + dy * k, s.c["moon"][1])
    s.sparks(amount=320)


def volcano(s):
    s.clouds()
    # Its top is open and glows, and smoke drifts away from it.
    for i in range(int(s.h * .40)):
        half = s.w * .10 + i * .72
        s.rect(s.x(.80) - half, s.y(.44) + i, 2 * half, 1, s.c["far"])
    s.glow(s.x(.80), s.y(.43), 17 * s.k, .9)
    for x, start, length in ((.76, .44, .22), (.83, .44, .30), (.88, .45, .15)):
        for i in range(int(s.h * length)):
            s.rect(s.x(x) + math.sin(i * .25 + x * 9) * 1.6 * s.k + (x - .8) * i, s.y(start) + i, max(1, 2 * s.k), 1, s.c["sky"][4])
    for x, y, r in ((.82, .33, 6), (.88, .26, 8), (.96, .18, 10)):
        s.disc(s.x(x), s.y(y), r * s.k, r * s.k * .7, s.c["far"], .75)
    s.peaks("mid", ((0, .47), (.08, .42), (.2, .24), (.4, .20), (.6, .22), (.8, .19), (1, .26)))
    s.water(s.y(.85), [s.c["mid"], s.c["sky"][2], s.c["sky"][3], s.c["sky"][4]])
    s.peaks("near", ((0, .24), (.13, .19), (.24, .06), (.4, .03), (.7, .03), (.85, .08), (1, .17)))
    s.sparks(s.c["moon"][1], 80, .1)


def swamp(s):
    """Still water with reeds, mushrooms and glowing flies."""
    s.hills("far", .33, (.04, 8, 1), (.03, 19, 0))
    s.hills("mid", .25, (.03, 7, 3))
    s.water(s.y(.80), [s.c["near"], s.c["mid"], s.c["far"], s.c["mist"]])
    for x, height, size in ((.10, .40, 13), (.23, .22, 8), (.90, .32, 11)):
        cx, top, foot, r = s.x(x), s.y(.84 - height), s.y(.84), size * s.k
        s.rect(cx - 1.5 * s.k, top, max(1, 3 * s.k), foot - top, s.c["near"])
        for i in range(int(r * .8) + 1):
            half = r * math.sqrt(max(0, 1 - (1 - i / (r * .8)) ** 2))
            s.rect(cx - half, top - r * .4 + i, 2 * half, 1, s.c["near"])
        for dx, dy in ((-.45, .05), (.1, -.15), (.5, .12)):
            s.disc(cx + dx * r, top + dy * r, 1.4 * s.k, s.k, s.c["mist"])
    for x, height in ((.36, .10), (.40, .14), (.44, .09), (.68, .13), (.72, .17), (.76, .11), (.97, .15)):
        s.rect(s.x(x), s.y(.90 - height), 1, s.y(height), s.c["near"])
        s.rect(s.x(x) - .5, s.y(.90 - height), max(1, 2 * s.k), 5 * s.k, s.c["near"])
    for x, y, r in ((.30, .90, 7), (.58, .87, 6), (.80, .94, 8)):
        s.disc(s.x(x), s.y(y), r * s.k, 2 * s.k, s.c["near"])
        s.rect(s.x(x) - r * s.k * .7, s.y(y) - 2 * s.k, r * s.k * 1.2, 1, s.c["mist"], .5)
    s.mist((.77,))
    s.sparks(s.c["moon"][1], 90, .35)


def crystal(s, x, foot, height, width, lean, dark="far"):
    """A pointed crystal with a bright and a dark side."""
    steps = max(2, int(height))
    for i in range(steps):
        at = i / steps
        w = max(1, width * (1 if at < .65 else (1 - at) / .35))
        cx = x + lean * at
        s.rect(cx - w / 2, foot - i, w, 1, s.c[dark])
        s.rect(cx - w / 2, foot - i, max(1, w * .4), 1, s.c["mist"])
        s.rect(cx - w / 2, foot - i, 1, 1, s.c["moon"][1], .9)


def crystal_cave(s):
    s.hanging("mid", .10, (.04, 6, 1), spikes=.12)
    s.hills("mid", .20, (.04, 6, 2))
    for x, height, width, lean in ((.07, .42, 9, -5), (.19, .27, 8, -7), (.29, .16, 6, -5), (.93, .46, 10, 4), (.81, .28, 8, 6), (.71, .15, 6, 5)):
        s.glow(s.x(x), s.y(.86 - height * .6), 13 * s.k, .35)
        crystal(s, s.x(x), s.y(.90), s.y(height), width * s.k, lean * s.k)
    s.hanging("near", .04, (.02, 9, 0), spikes=.08)
    s.hills("near", .11, (.025, 9, 1))
    s.sparks("ffffff", 120, .1)


def mineshaft(s):
    """Wooden supports, a lantern, and a cart with ore on its rails."""
    for x, y, r in ((.12, .30, 3), (.88, .22, 4), (.93, .52, 3), (.07, .60, 4), (.80, .08, 3)):
        for dx, dy in ((0, 0), (1.6, 1), (-1, 1.8)):
            s.rect(s.x(x) + dx * s.k * 2, s.y(y) + dy * s.k * 2, max(1, r * s.k * .7), max(1, r * s.k * .7), s.c["mist"], .75)
    s.hanging("near", .05, (.015, 11, 0))
    for x, color in ((.17, "far"), (.79, "far"), (.01, "near"), (.93, "near")):
        w, top = (4 if color == "far" else 7) * s.k, .16 if color == "far" else .05
        s.rect(s.x(x), s.y(top), max(1, w), s.h, s.c[color])
    s.rect(s.x(.13), s.y(.15), s.w * .75, max(1, 4 * s.k), s.c["far"])
    s.rect(0, s.y(.04), s.w, 7 * s.k, s.c["near"])
    for x in (.12, .88):
        s.line(s.x(x), s.y(.08), s.x(x), s.y(.24), s.c["near"])
        s.glow(s.x(x), s.y(.27), 12 * s.k, .8)
        s.rect(s.x(x) - 2.5 * s.k, s.y(.24), max(2, 5 * s.k), max(2, 6 * s.k), s.c["near"])
        s.rect(s.x(x) - 1.5 * s.k, s.y(.24) + 1.5 * s.k, max(1, 3 * s.k), max(1, 3.5 * s.k), s.c["moon"][1])
    s.hills("mid", .19, (.02, 8, 1))
    k, x, y = max(.55, s.k), s.x(.70), s.y(.78)
    for i, r in enumerate((3, 4, 3)):
        s.disc(x - 6 * k + i * 6 * k, y - k, r * k, r * k, s.c["mist"])
        s.dot(x - 7 * k + i * 6 * k, y - 3 * k, "ffffff")
    for i in range(int(9 * k)):
        s.rect(x - 11 * k + i * .4, y + i, 22 * k - i * .8, 1, s.c["near"])
    s.rect(x - 11 * k, y, 22 * k, 1, s.c["mist"], .7)
    s.hills("near", .10, (.008, 6, 0))
    for side in (-6, 6):
        s.disc(x + side * k, y + 10 * k, 2.4 * k, 2.4 * k, s.c["far"])
    s.rect(0, y + 12.5 * k, s.w, 1, s.c["mist"], .8)
    for i in range(0, s.w, max(4, int(8 * s.k))):
        s.rect(i, y + 12.5 * k + 1, max(1, 3 * s.k), max(1, 2 * s.k), s.c["mid"])
    s.sparks()


def ice_cave(s):
    ice = s.c["moon"][1]
    s.hanging("mid", .13, (.04, 5, 2), spikes=.17)
    for x, length, width in ((.05, .36, 9), (.14, .22, 6), (.25, .13, 5), (.77, .15, 5), (.87, .27, 7), (.96, .40, 9)):
        for i in range(int(s.h * length)):
            w = width * s.k * (1 - i / (s.h * length))
            s.rect(s.x(x) - w / 2, i, max(1, w), 1, s.c["mist"], .85)
            s.rect(s.x(x) - w / 2, i, max(1, w * .3), 1, ice)
    s.hills("mid", .22, (.05, 6, .6))
    for x, height, width, lean in ((.10, .22, 9, 3), (.21, .13, 6, -4), (.90, .24, 9, -3), (.79, .13, 6, 4)):
        crystal(s, s.x(x), s.y(.88), s.y(height), width * s.k, lean * s.k)
    s.hills("near", .13, (.03, 7, 2))
    for x in range(s.w):
        s.dot(x, s.h - int(s.h * (.13 + .03 * math.sin(x / s.w * 7 + 2))), ice, .8)
    s.mist((.93,))
    s.sparks("ffffff", 75, .05)


def temple(s):
    """Ruins of the old gods for the Mythological Ritual."""
    s.clouds()
    s.hills("far", .30, (.05, 5, 1))
    marble, shade = s.c["mist"], s.c["far"]

    def column(x, top, foot, width):
        w = max(2, width * s.k)
        s.rect(s.x(x) - w / 2, s.y(top), w, s.y(foot - top), marble)
        for i in range(int(w)):
            if i % 3 == 2:
                s.rect(s.x(x) - w / 2 + i, s.y(top), 1, s.y(foot - top), shade, .6)
        s.rect(s.x(x) + w / 4, s.y(top), max(1, w / 4), s.y(foot - top), shade, .55)
        for y in (top, foot - .02):
            s.rect(s.x(x) - w / 2 - 1.5 * s.k, s.y(y), w + 3 * s.k, max(1, 3 * s.k), marble)

    s.hills("mid", .20, (.02, 5, 4))
    for x, top in ((.70, .42), (.82, .42), (.94, .42)):
        column(x, top, .82, 6)
    s.rect(s.x(.65), s.y(.39), s.w, max(1, 4 * s.k), marble)
    for i in range(int(12 * s.k)):
        s.rect(s.x(.65) + i * 2.1, s.y(.39) - i - 1, s.w, 1, marble if i % 4 else shade)
    column(.07, .34, .85, 8)
    column(.22, .66, .85, 7)
    s.rect(s.x(.65), s.y(.81), s.w, max(1, 3 * s.k), marble)
    s.hills("near", .13, (.02, 7, 2), tufts=True)
    s.rect(s.x(.36), s.y(.87), 15 * s.k, max(2, 5 * s.k), marble)
    s.rect(s.x(.36), s.y(.87) + 3 * s.k, 15 * s.k, max(1, 2 * s.k), shade, .7)
    s.mist((.85, .94))
    s.sparks()


def forest(s):
    """Large trees with round crowns, and rays between them."""
    s.hills("far", .30, (.04, 8, 1), (.03, 17, 0))
    for x, top, size, color in ((.20, .44, 11, "far"), (.80, .42, 12, "far"), (.04, .30, 18, "mid"), (.96, .26, 20, "mid")):
        r = size * s.k
        s.rect(s.x(x) - r * .16, s.y(top), max(1, r * .32), s.y(.88 - top), s.c[color])
        for dx, dy, part in ((0, 0, 1), (-.75, .35, .7), (.75, .3, .72), (-.35, -.55, .65), (.4, -.5, .7)):
            s.disc(s.x(x) + dx * r, s.y(top) + dy * r, part * r, part * r * .8, s.c[color])
        for dx, dy in ((-.5, -.6), (.2, -.8), (-.9, .1), (.7, -.2), (.1, -.1), (-.3, .3)):
            s.rect(s.x(x) + dx * r, s.y(top) + dy * r, max(1, 3 * s.k), 1, s.c["mist"], .55)
    s.hills("mid", .20, (.03, 6, 0))
    for x, height in ((.30, .10), (.68, .08)):
        s.rect(s.x(x) - 2.5 * s.k, s.y(.86 - height), max(2, 6 * s.k), s.y(height), s.c["near"])
        s.rect(s.x(x) - 2.5 * s.k, s.y(.86 - height), max(2, 6 * s.k), 1, s.c["mist"])
    s.hills("near", .12, (.03, 7, 2.4), tufts=True)
    for x in (.12, .42, .56, .84):
        s.rect(s.x(x), s.y(.86), 1, max(1, 4 * s.k), s.c["mist"], .8)
        s.disc(s.x(x), s.y(.86), 1.3 * s.k, s.k, s.c["moon"][1])
    s.mist((.80,))
    s.sparks(s.c["moon"][1], 150, .25)


def garden(s):
    """A windmill and a barn above rows of crops."""
    s.clouds()
    s.hills("far", .28, (.04, 5, 2))
    k, x, y = max(.5, s.k), s.x(.84), s.y(.48)
    for i in range(int(s.h * .33)):
        half = 5 * k + i * .13
        s.rect(x - half, y + i, 2 * half, 1, s.c["mid"])
    s.triangle(x, y - 6 * k, 13 * k, 7 * k, s.c["mid"])
    s.rect(x - k, y + 14 * k, max(1, 3 * k), 4 * k, s.c["moon"][1], .9)
    for turn in range(4):
        a = turn * math.pi / 2 + .5
        s.line(x, y, x + math.cos(a) * 19 * k, y + math.sin(a) * 19 * k, s.c["near"], 1.4 * k)
        for i in range(6, 19):
            px, py = x + math.cos(a) * i * k, y + math.sin(a) * i * k
            s.line(px, py, px - math.sin(a) * 5 * k, py + math.cos(a) * 5 * k, s.c["mist"], alpha=.28)
    bx, by = s.x(.13), s.y(.66)
    s.rect(bx - 9 * k, by, 18 * k, s.y(.14), s.c["mid"])
    s.triangle(bx, by - 9 * k, 23 * k, 10 * k, s.c["mid"])
    s.rect(bx - 3 * k, by + 5 * k, max(2, 6 * k), 8 * k, s.c["mist"], .75)
    s.hills("mid", .21, (.012, 6, 1))
    s.rect(0, s.y(.80), s.w, s.h, s.c["near"])
    # Rows that meet in the distance, with ears of wheat between them.
    for i in range(-7, 8):
        s.line(s.x(.5) + i * s.w * .05, s.y(.80), s.x(.5) + i * s.w * .16, s.h, s.c["far"], alpha=.9)
    for row, y in enumerate((.80, .86, .93)):
        gap = max(3, int((4 + row * 1.5) * s.k))
        for x in range(row % 2 * gap // 2, s.w, gap):
            height = max(2, (4 + row * 2) * s.k)
            s.rect(x, s.y(y) - height * .4, 1, height, s.c["mist"], .85)
            s.dot(x, s.y(y) - height * .4 - 1, s.c["moon"][1])
    s.sparks()


def winter_village(s):
    """Jerry's Workshop: a snowy house, a decorated tree and presents."""
    snow, warm = s.c["moon"][1], s.c["sky"][4]
    s.peaks("far", ((0, .36), (.16, .47), (.35, .28), (.6, .25), (.84, .50), (1, .38)), snow)
    s.hills("mid", .24, (.03, 6, 1))
    k = max(.5, s.k)
    x, y = s.x(.84), s.y(.67)
    s.rect(x - 10 * k, y, 20 * k, s.y(.2), s.c["near"])
    s.rect(x + 4 * k, y - 14 * k, 4 * k, 8 * k, s.c["near"])
    s.triangle(x, y - 12 * k, 27 * k, 13 * k, s.c["near"])
    for i in range(int(12 * k)):
        for side in (-1, 1):
            s.rect(x + side * i * 1.1 - 1, y - 12 * k + i, max(2, 2.6 * k), max(1, 1.4 * k), snow)
    for dx in (-6, 2):
        s.rect(x + dx * k, y + 4 * k, max(1, 4 * k), max(1, 4 * k), warm)
        s.glow(x + dx * k + 2 * k, y + 6 * k, 6 * k, .5)
    tx, foot = s.x(.15), s.y(.87)
    s.pine(tx, foot, s.y(.50), s.c["near"], snow)
    for i, (dx, up) in enumerate(((0, .38), (-4, .30), (5, .27), (-7, .19), (1, .20), (8, .15), (-3, .11), (5, .10))):
        s.rect(tx + dx * k, foot - s.y(up), max(1, 1.6 * k), max(1, 1.6 * k), warm if i % 2 else snow)
    s.glow(tx, foot - s.y(.50), 6 * k, .9)
    s.rect(tx - k, foot - s.y(.50) - k, max(1, 2 * k), max(1, 2 * k), "ffffff")
    for x in range(s.w):
        top = int(s.h * (.15 + .025 * math.sin(x / s.w * 6 + 2)))
        for y in range(top):
            s.dot(x, s.h - 1 - y, mix([snow, s.c["mist"], s.c["far"]], (top - y) / top * .8))
    for x, y, size, color in ((.36, .84, 9, "near"), (.49, .87, 7, "mid"), (.62, .85, 8, "near")):
        w = max(3, size * s.k)
        s.rect(s.x(x), s.y(y), w, w * .85, s.c[color])
        s.rect(s.x(x) + w / 2 - .5, s.y(y), max(1, 1.5 * s.k), w * .85, warm)
        s.rect(s.x(x), s.y(y) + w * .3, w, max(1, 1.2 * s.k), warm)
        s.rect(s.x(x) + w / 2 - 2 * s.k, s.y(y) - 2 * s.k, max(1, 4.5 * s.k), max(1, 1.5 * s.k), warm)
    s.sparks("ffffff", 60, .02)


def rainbow(s):
    """For dyes: every colour in the sky, and flasks with paint."""
    colors = ("ff5a5a", "ffa04a", "ffe45a", "6ae07a", "5ab4ff", "a87aff")
    cx, cy, band = s.x(.5), s.y(.80), max(1, 3.4 * s.k)
    for y in range(s.h):
        for x in range(s.w):
            ring = (s.w * .60 - math.hypot(x - cx, y - cy)) / band
            if 0 <= ring < len(colors):
                s.dot(x, y, colors[int(ring)], .62)
    s.clouds()
    s.hills("far", .27, (.04, 6, .5))
    s.hills("mid", .20, (.03, 7, 3))
    s.hills("near", .12, (.02, 7, 1.5), tufts=True)
    for i, (x, y, size) in enumerate(((.11, .82, 7), (.27, .88, 5), (.42, .89, 4), (.60, .89, 4), (.74, .87, 5), (.90, .82, 7))):
        r = max(1.8, size * s.k)
        s.rect(s.x(x) - r * .35, s.y(y) - r * 1.9, max(1, r * .7), r * 1.4, s.c["mist"], .85)
        s.rect(s.x(x) - r * .6, s.y(y) - r * 2, max(2, r * 1.2), max(1, r * .3), s.c["moon"][1])
        s.disc(s.x(x), s.y(y), r, r, s.c["mist"])
        for dy in range(int(-r * .2), int(r * .8) + 1):
            half = math.sqrt(max(0, (r * .8) ** 2 - dy ** 2))
            s.rect(s.x(x) - half, s.y(y) + dy, max(1, 2 * half), 1, colors[i])
        s.rect(s.x(x) - r * .5, s.y(y) - r * .5, max(1, r * .3), max(1, r * .3), "ffffff")
    s.sparks()


OUTDOORS = (kuudra_hollow, ocean, volcano, swamp, temple, forest, garden, winter_village, rainbow)
INDOORS = (dungeon, wither_arena, crystal_cave, mineshaft, ice_cave)
