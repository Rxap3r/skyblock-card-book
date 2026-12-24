"""What all scenes share: the colours of each tier, the sky, and shapes such as hills and trees."""
import math

import numpy as np

from .canvas import Canvas, dither, mix, ramp

SKY = {
    "common": dict(sky=["17130f", "2c251e", "4a4035", "7a6c5a", "c4b295"], moon=["dccfb4", "fff6e2"],
                   far="40362b", mid="2c241c", near="15100c", mist="b5a68c"),
    "uncommon": dict(sky=["08201a", "0f3a2c", "1f6243", "569a5c", "c2dc96"], moon=["d6e8b8", "f8ffe4"],
                     far="1c4e38", mid="11382a", near="081e18", mist="a4d69a"),
    "rare": dict(sky=["0a1226", "12244a", "234a7e", "4b86b5", "a8d3dc"], moon=["c4d8e8", "f2fbff"],
                 far="1c3a62", mid="11264a", near="081430", mist="8fc4dd"),
    "very_rare": dict(sky=["12082a", "2a1252", "572388", "9a48bd", "e9a0dc"], moon=["e0bdf2", "fff0ff"],
                      far="41206e", mid="27114c", near="130728", mist="d59af0"),
    "insane": dict(sky=["1c0414", "4c0a24", "96182c", "e0502f", "ffb95c"], moon=["ffc27a", "fff2c4"],
                   far="70142c", mid="420a20", near="1e0412", mist="ff9a6a"),
    "holo": dict(sky=["071630", "0d3a5c", "14788a", "46c2a6", "d6f7c0"], moon=["d8fff0", "ffffff"],
                 far="145a70", mid="0c3850", near="061a30", mist="b8fff0"),
}
CRATERS = ((-.45, -.35, .17), (.35, -.5, .11), (.5, .2, .2), (-.2, .5, .13), (-.6, .2, .08))


class Scene(Canvas):
    def __init__(self, width, height, tier):
        super().__init__(width, height)
        self.tier = tier
        self.c = SKY[tier]
        self.random = np.random.default_rng(1)
        # Size of details: 1 on the large card.
        self.k = width / 90
        self.moon = width * .5, height * .40, width * .36

    def x(self, part):
        return self.w * part

    def y(self, part):
        return self.h * part

    def sky(self, indoors=False):
        """Indoors there are no stars, and the moon becomes a plain light."""
        mx, my, _ = self.moon
        for y in range(self.h):
            for x in range(self.w):
                self.dot(x, y, ramp(self.c["sky"], y / self.h * 1.02 + dither(x, y) * .16))
        for _ in range(0 if indoors else int(self.w * self.h / 110)):
            x, y = self.random.integers(0, self.w), self.random.integers(0, int(self.h * .55))
            self.dot(x, y, "ffffff", self.random.choice([.35, .6, .95]))
        if self.tier in ("insane", "holo"):
            for y in range(self.h):
                for x in range(self.w):
                    if math.sin(math.atan2(y - my, x - mx) * 9 + .5) > .35:
                        fade = max(0, 1 - math.hypot(x - mx, y - my) / (self.w * .95))
                        self.dot(x, y, self.c["moon"][0], .13 * fade)
        if self.tier == "holo" and not indoors:
            self.northern_lights()
        self.draw_moon(() if indoors else CRATERS)

    def northern_lights(self):
        depth = int(self.h * .16)
        for x in range(self.w):
            for band, color in enumerate(("5cffc8", "7ab8ff", "d48cff")):
                top = self.h * (.13 + .09 * band) + math.sin(x / self.w * 7 + band * 1.7) * self.h * .045
                for d in range(depth):
                    self.dot(x, top + d, color, .34 * (1 - d / depth) * (1 if (x + band) % 3 else .5))

    def draw_moon(self, craters):
        mx, my, r = self.moon
        pale, bright = self.c["moon"]
        for y in range(self.h):
            for x in range(self.w):
                d = math.hypot(x - mx, y - my)
                if d < r:
                    shade = .5 + (x - mx + y - my) / r / 2.6 + dither(x, y) * .25
                    self.dot(x, y, mix([bright, pale], shade), .8)
                    if any(math.hypot(x - mx - cx * r, y - my - cy * r) < size * r for cx, cy, size in craters):
                        self.dot(x, y, pale, .55)
                elif d < r * 1.45:
                    fade = 1 - (d - r) / (r * .45)
                    self.dot(x, y, pale, (.34 if dither(x, y) < .2 else .16) * fade)

    def clouds(self):
        for y, start, end in ((.30, .02, .42), (.33, .1, .5), (.52, .55, 1), (.55, .48, .93), (.17, .6, .9)):
            for x in range(int(self.w * start), int(self.w * end)):
                self.dot(x, self.h * y + (math.sin(x * .5) > .6), self.c["mist"], .5)

    def hills(self, color, height, *waves, tufts=False):
        """Each wave is (height, length, start)."""
        for x in range(self.w):
            top = self.h * (height + sum(a * math.sin(x / self.w * b + s) for a, b, s in waves))
            if tufts:
                top += (2 if x % 5 == 0 else 0) + (1 if x % 7 == 2 else 0)
            for y in range(int(top)):
                self.dot(x, self.h - 1 - y, self.c[color])

    def peaks(self, color, points, capped=None):
        """Mountains or rocks: a line through points of (x, height), jagged a little."""
        for x in range(self.w):
            at = x / self.w
            for (x0, h0), (x1, h1) in zip(points, points[1:]):
                if x0 <= at <= x1:
                    top = self.h * (h0 + (h1 - h0) * (at - x0) / (x1 - x0)) + (x * 7 % 3 - 1) * self.k
                    for y in range(int(top)):
                        cap = capped and top - y < self.h * .035 + (x * 5 % 3) * self.k and top > self.h * .27
                        self.dot(x, self.h - 1 - y, capped if cap else self.c[color])

    def mist(self, rows=(.76, .82, .89)):
        for band, row in enumerate(rows):
            for x in range(self.w):
                if math.sin(x / self.w * 9 + band * 2.2) > -.25:
                    y = self.h * row + math.sin(x * .21 + band) * 1.3
                    self.dot(x, y, self.c["mist"], .3)
                    self.dot(x, y + 1, self.c["mist"], .16)

    def sparks(self, color=None, amount=260, top=.3):
        for _ in range(int(self.w * self.h / amount)):
            x, y = self.random.integers(0, self.w), self.random.integers(int(self.h * top), self.h)
            self.dot(x, y, color or self.c["moon"][0], self.random.choice([.5, .8]))

    def branch(self, x, y, angle, length, thick):
        for i in range(int(length)):
            x += math.cos(angle)
            y += math.sin(angle)
            angle += math.sin(i * .6 + length) * .09
            self.rect(x - thick / 2, y, max(1, thick), 1.2, self.c["near"])
            if i and i % max(3, int(length * .38)) == 0 and length > 4:
                self.branch(x, y, angle + (.8 if i // 3 % 2 else -.8), length * .55, thick * .55)

    def pine(self, x, foot, height, color, snow=None):
        self.rect(x - self.k / 2, foot - height * .2, max(1, 2 * self.k), height * .2, color)
        for step in range(3):
            top, width = foot - height + step * height * .24, height * (.26 + .13 * step)
            self.triangle(x, top, width, height * .34, color)
            if snow:
                self.triangle(x, top, width * .4, height * .11, snow, .75)

    def disc(self, cx, cy, rx, ry, color, alpha=1.0):
        for y in range(int(-ry), int(ry) + 1):
            for x in range(int(-rx), int(rx) + 1):
                if (x / max(rx, .5)) ** 2 + (y / max(ry, .5)) ** 2 <= 1:
                    self.dot(cx + x, cy + y, color, alpha)

    def glow(self, cx, cy, r, alpha=.5):
        for y in range(int(-r), int(r) + 1):
            for x in range(int(-r), int(r) + 1):
                self.dot(cx + x, cy + y, self.c["moon"][0], alpha * max(0, 1 - math.hypot(x, y) / r))

    def hanging(self, color, height, *waves, spikes=0):
        """The ceiling of a cave, like hills upside down, with spikes of stone."""
        for x in range(self.w):
            drop = self.h * (height + sum(a * math.sin(x / self.w * b + s) for a, b, s in waves))
            near = abs((x / self.w * 9 + .5) % 1 - .5) * 2
            drop += self.h * spikes * max(0, 1 - near * 2.2) * (.5 + .5 * math.sin(x // (self.w / 9) * 2.3))
            for y in range(int(max(0, drop))):
                self.dot(x, y, self.c[color])

    def water(self, top, colors):
        """Waves from this height down to the lower edge. The light lies on them in the middle."""
        for y in range(int(top), self.h):
            for x in range(self.w):
                wave = .5 + .5 * math.sin(x * .33 + y * 1.9) * math.sin(x * .11 - y * .7)
                shine = max(0, .35 - abs(x / self.w - .5)) * .9
                self.dot(x, y, ramp(colors, wave * .8 + shine - (y - top) / self.h * 1.6))
        self.rect(0, int(top), self.w, 1, self.c["mist"], .7)
