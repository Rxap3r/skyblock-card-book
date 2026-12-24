# Project plan

## Goal

Make rare SkyBlock drops feel special: each notable drop becomes a card that is revealed on screen
and kept in a collection book. It is a collection and display mod. It is not a profit tracker, not a
macro, and it gives no advantage in play.

## Decisions (settled, don't reopen)

| Date | Decision | Why |
|---|---|---|
| 2026-12-23 | Client-side Fabric mod in Java | Most current SkyBlock mods use Fabric |
| 2026-12-23 | Minecraft 26.2 only, one version at a time (Java 25). Replaces "26.3 first" | Decided by the owner: the mod has to run on the version it is played and checked on. The same code also passed all tests on 26.3, so moving up later is a change of two lines in `gradle.properties` |
| 2026-12-23 | Public repository | The mod is meant to be public anyway |
| 2026-12-23 | The look follows the game: real item models, Minecraft menu textures, font and tooltips | The owner wants it as close to the in-game designs as possible |
| 2026-12-23 | Game assets are loaded from the player's game, never stored here | Copyright, and texture packs keep working |
| 2026-12-23 | The mockup in `reference/early-alpha/` is an early idea, not the final look | Its layout and reveal stay. Its art style is not the default, but may return as a second card style (see Ideas) |
| 2026-12-23 | Slayers is the first finished activity | Small, clear set of drops to prove the idea |
| 2026-12-23 | Tiers by drop chance without Magic Find: Common above 10% and Uncommon above 1% (both added 2026-12-24), Rare above 0.25%, Very Rare above 0.1%, Insane above 0.05%, Holo up to 0.05% | A card's tier never changes. Holo stays special: 12 of 68 cards |
| 2026-12-23 | No cards for attribute shards and the enchanted book bundle | Several drops share these names, so chat doesn't say which one it was |
| 2026-12-23 | Card data comes from the NotEnoughUpdates item repository | MIT licence, complete, kept up to date. Heads are stored as a reference to Mojang's server, not as pictures |
| 2026-12-23 | Collections are keyed by the profile id, not its name | Names can be reused after a profile is deleted |
| 2026-12-23 | Every announced drop is saved, even without a card | Later card lists can fill in older drops |
| 2026-12-23 | Detection and a simple book first, then the reveal, then effects and extras | Each stage is usable alone |
| 2026-12-23 | The reveal is drawn over the game and is not a menu, also in full screen | It must never take the mouse or stop the player's movement |
| 2026-12-23 | A summary starts at three waiting cards. By tier, Holo cards are never part of it | A Holo card should keep its moment |
| 2026-12-23 | "Off during boss fights" is on by default and means the cards wait, not that they are lost | A full screen card in a fight could cost the player the boss |
| 2026-12-23 | All sounds are Minecraft's own, with a "Reveal sounds" switch that is on by default | No sound files to license, and resource packs can change them. Sound without a switch would annoy |
| 2026-12-23 | Rainbow foil only on Holo cards, below the item | Keeps Holo special, and the item keeps its own colours |
| 2026-12-23 | Sacks are not read | Bought items land in sacks too and don't count. Hardly any card can go into a sack, and rare drops are announced in chat anyway |
| 2026-12-23 | Chest loot is read from chat, not from the open chest | A chest also shows loot the player doesn't buy. If chat turns out to miss items, reading the opened chest is the next step |
| 2026-12-23 | The chance on a card is the best one from any source, and one card stands for all rarities of a pet | An item has one card, whatever dropped it. The pet message names no rarity in plain text |
| 2026-12-23 | Kuudra and Crystal Nucleus chances come from the wiki | The item repository has no chances for them. The wiki calls its Kuudra numbers unconfirmed |
| 2026-12-23 | From loot lists, gifts and special catches only items with a card are saved | They also name everyday items, which would fill up the file |
| 2026-12-23 | The same item in two different messages within 3 seconds is one drop | The game can announce a drop in two ways. The same message twice is two drops |
| 2026-12-23 | Frames: iron after 3, gold after 10, diamond after 25 | Small upgrades, so the tier colour stays the main thing |
| 2026-12-23 | A card marked by hand counts as found once, also for progress, frames and a complete page. Its picture is plain paper without foil | It is the player's own book, but a real drop should look better |
| 2026-12-23 | Real drops can't be removed in the book, only marks can | A lost drop can't be recovered |
| 2026-12-23 | Cards collected before the glow existed don't glow | They would all light up after an update |
| 2026-12-23 | The book is a real book with cover, pages and card frames, drawn by the mod itself. Replaces Minecraft's grey menu look for the book. Real items, Minecraft's font and tooltips stay, and so does the plain look of the settings page | Asked for by the owner: the grey version worked but looked like a debug menu |
| 2026-12-23 | Twelve cards at a time. Longer pages go on over the leaf | Cards need the size to look like cards |
| 2026-12-23 | Second design, approved from a draft: large book of 480 x 270 menu pixels, frames like steel, amethyst, ruby and gold, and a scene for each kind of page. Insane is red-orange instead of pink, and its name is written in red | It should look like a real collection. Red-orange is easier to tell from Very Rare |
| 2026-12-23 | One layout for all windows. If it doesn't fit, the whole book is drawn smaller, in whole screen pixels where possible | A second layout for small windows would have to be kept in step for ever |
| 2026-12-23 | 20 scenes for the 25 pages, `hills` only for new pages | Similar pages, such as the dungeon floors, can share one. A new page is never without a picture |
| 2026-12-24 | The book works like the Museum: every tool, weapon, armor piece and special item that drops gets a card, whatever its chance. Replaces the limit of 1% | Decided by the owner. The point is where an item comes from, not only how rare it is |
| 2026-12-24 | What fits no other page goes on "Odds and Ends" in the Misc tab, starting with the Cake Soul. It is one card, whatever its colour | Decided by the owner. The colour isn't part of the item name |
| 2026-12-24 | Common and Uncommon cards are revealed on screen only the first time. Every one is counted | "Rare" keeps its meaning, and a popup for every dragon helmet would annoy |
| 2026-12-24 | No cards for what players collect in stacks (potatoes, Corleonite, dragon fragments, shards), and none for items that can only be crafted or bought | Decided by the owner |
| 2026-12-24 | New items in the inventory count as drops while no menu is open, or when they come out of a reward chest. Not after buying, trading, crafting or taking something out of storage | Common drops such as dragon armor are never announced in chat |
| 2026-12-24 | Picked up gear counts every time, by the game's own id of the item. Items without one only count for a missing card | A stack can't be told apart from one the player had before |
| 2026-12-24 | One page per dungeon floor, and a Master Mode page with everything that only drops there. An item that drops in both is on its normal floor, with that floor's chance | Chat doesn't say in which mode an item dropped, so two cards for one item couldn't be told apart |
| 2026-12-24 | Dungeon chest chances come from the wiki's table for each floor: the chest with the best chance, without bonuses | More exact and more recent than the item repository |
| 2026-12-24 | `/cardbook` opens the book, next to the K key. The game never sends it to the server | The key alone was not found in the first test |

## Stages

Each stage ends in a working, tested state before the next one starts.

- [ ] Stage 1 (built, still to be confirmed on Hypixel): detect Slayer drops from chat, save them per profile, and show them in a simple book
  that opens with a key (real items, silhouettes for missing cards, hover shows the source, clicking a card shows it large with its
  details)
- [ ] Stage 2 (built, still to be confirmed on Hypixel): drop reveal, with a queue for several drops (a "3 new cards"
  summary if many land at once or during a fight) and an "off during boss fights" switch.
  Two sizes: a side popup (a small card slides in at the screen edge, flips, slides out) and full
  screen (face down, flip, fly into the book). The popup comes first. A "Reveal size" setting offers
  "By tier" (default: full screen for Holo only), "Always side popup", "Always full screen" and "Off"
- [ ] Stage 3 (built, still to be confirmed in play): effects: rays, sound, holo foil, card tilt
- [ ] Stage 4 (built, still to be confirmed on Hypixel): reward chests and sacks, then the other tabs: Dungeons, Kuudra, Fishing, Mining, Misc
- [ ] Stage 5 (built, still to be confirmed in play): extras: search, "missing only" filter, total progress, marking old drops by hand, card
  levels from duplicates (small frame upgrades), a reward for completing a page (such as a gold page
  border), settings for reveal position and sound

## How it should work

- Only notable drops become cards, not every item. Items the player bought don't count.
- One drop can appear in chat, the inventory and a sack. It counts once.
- Six tiers: Common, Uncommon, Rare, Very Rare, Insane, Holo. Proposal: base them on the drop chance without Magic
  Find, so a card's tier never changes.
- The card list (source, base chance, tier, page) is a data file, separate from the code.
- Drawing a card is separate from detection and saved data, behind one card style interface, so a
  second style can be added without touching anything else.
- Card details: first found, times dropped, best Magic Find, drop chance and source, value when it
  dropped, and later the full drop history.
- Book layout: a tab per activity, a page per boss or area, card grid on the left, large card and
  details on the right.
- The side popup never blocks the view, the mouse or movement.
- New cards glow until the player has looked at them. Hand-marked cards look slightly different.

## Ideas

Unsorted wishes from the owner. Don't build these without asking.

- A "Card style" setting: "In-game" (default) or "Card book", the pixel-art frames and backgrounds
  from `reference/early-alpha/`. Both show the real item, so no art per item is needed. Fits Stage 3
- Custom art for Holo cards only
- Filling in drops from before the mod was installed. The Hypixel API may cover part of it, but not a
  full drop history
