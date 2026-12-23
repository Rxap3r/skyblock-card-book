# SkyBlock Card Book

A Fabric mod for Hypixel SkyBlock that turns your rare drops into collectible cards. A drop lands as a
face-down card, flips over and flies into your collection book.

**Status: in development. There is nothing to download yet.**

![Early mockup of the collection book](reference/early-alpha/book.png)

*Early mockup with sample data. The finished mod will look closer to the game.*

## Working so far

- Rare Slayer drops become cards as soon as the game announces them in chat
- A book that opens with **K** (change it under Options → Controls), with a page per Slayer boss
- A reveal when a card drops: a small popup at the side, or the full screen for Holo cards. Several cards
  at once become a summary, and cards wait until your Slayer boss is dead
- Effects: holo foil, rays of light, sounds, and a card that leans towards your mouse
- Settings for the reveal, behind the **Settings** button in the book
- Silhouettes for missing cards, and where they drop when you hover over them
- Four card tiers based on drop chance: Rare, Very Rare, Insane and Holo
- A separate collection for each SkyBlock profile, stored only on your computer in
  `config/skyblock-card-book/collections`, with daily backups

## Planned

- Tabs for Dungeons, Kuudra, Fishing, Mining and more

The mod only shows things. It never plays for you.

The card list is based on data from the NotEnoughUpdates project, see [THIRD_PARTY.md](THIRD_PARTY.md).

Not affiliated with or endorsed by Hypixel, Mojang or Microsoft.
