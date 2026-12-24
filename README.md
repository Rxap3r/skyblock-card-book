# SkyBlock Card Book

A Fabric mod for Hypixel SkyBlock that turns your rare drops into collectible cards. A drop lands as a
face-down card, flips over and flies into your collection book.

**Status: in development. There is nothing to download yet.**

![Early mockup of the collection book](reference/early-alpha/book.png)

*Early mockup with sample data. The finished mod shows the real items from the game.*

## Working so far

- Like a museum for drops: tools, weapons, armor and special items become cards when the game announces them in
  chat or you pick them up: 605 cards from Slayers, Dungeons,
  Kuudra, Fishing, Mining and more
- A book that opens with **K** (change it under Options → Controls) or the command `/cardbook`, with a tab per activity and a page per boss or area
- A reveal when a card drops: a small popup at the side, or the full screen for Holo cards. Several cards
  at once become a summary, and cards wait until your Slayer boss is dead
- Effects: holo foil, rays of light, sounds, and a card that leans towards your mouse
- Settings for the reveal, behind the **Settings** button in the book
- Silhouettes for missing cards, and where they drop when you hover over them
- Six card tiers based on drop chance: Common, Uncommon, Rare, Very Rare, Insane and Holo
- Search, a "Missing" filter, total progress, and golden borders for complete pages
- Card frames that improve with duplicates, and a button to mark drops from before the mod
- A separate collection for each SkyBlock profile, stored only on your computer in
  `config/skyblock-card-book/collections`, with daily backups

## Planned

- A first release, once everything is confirmed on Hypixel

The mod only shows things. It never plays for you.

The card list is based on data from the NotEnoughUpdates project and the
Hypixel SkyBlock Wiki, see [THIRD_PARTY.md](THIRD_PARTY.md).

Not affiliated with or endorsed by Hypixel, Mojang or Microsoft.
