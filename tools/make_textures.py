"""Draws the mod's own textures: the book and the cards. All art is original.

Run after a change, then commit the pictures:  python3 tools/make_textures.py
Needs Python 3 with numpy and Pillow. The drawings themselves are in the textures folder beside it.
"""
import shutil

from textures import book, cards, scenes
from textures.canvas import OUT, TIERS


def main():
    # Pictures that are no longer drawn must not stay behind.
    shutil.rmtree(OUT, ignore_errors=True)
    for size in cards.SIZES:
        for tier in TIERS:
            cards.frame(size, tier).save(f"card/{size.name}_{tier}")
            cards.frame(size, tier, marked=True).save(f"card/{size.name}_{tier}_marked")
            for name in scenes.SCENES:
                scenes.draw(name, *size.picture, tier).save(f"scene/{size.name}_{name}_{tier}")
        scenes.paper(*size.picture).save(f"scene/{size.name}_paper")
        cards.missing(size).save(f"card/{size.name}_missing")
        cards.back(size).save(f"card/{size.name}_back")
        for level in cards.LEVELS:
            cards.level_corners(size, level).save(f"card/{size.name}_{level}")
    book.cover(False).save("book/cover")
    book.cover(True).save("book/cover_complete")
    book.tab(False).save("book/tab")
    book.tab(True).save("book/tab_selected")
    for state in ("normal", "highlighted", "on"):
        book.button(state).save("book/button" + ("" if state == "normal" else "_" + state), 3)
    book.field(False).save("book/field", 3)
    book.field(True).save("book/field_focused", 3)
    for name, right in (("previous", False), ("next", True)):
        book.page_corner(right, False).save(f"book/{name}")
        book.page_corner(right, True).save(f"book/{name}_highlighted")
    for name, rows in book.SIGNS.items():
        book.sign(rows).save(f"book/{name}")
    book.new_dot().save("book/new")


if __name__ == "__main__":
    main()
