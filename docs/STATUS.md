# Status

Where the project stands, for the next session. Keep it under one page and replace old text.

**Don't write "released" or "in a pull request" here.** That is out of date the moment the owner
merges. Look it up instead:

```bash
git ls-remote --tags origin
```

```bash
git log --oneline origin/main..origin/dev
```

## In progress

- Stages 1 to 5 are built and work in the real game with made-up messages. They still have to be
  confirmed on Hypixel
- The second design is built, with a scene for every page. The owner has seen it in a video and pictures and
  asked for no more changes

## Next

- First feedback from the test build is built in: `/cardbook`, 635 instead of 282 cards, a page per dungeon floor, one for
  Master Mode and one for dragons, and items that are picked up count too. Next is a new test build, when the owner asks, and the check on Hypixel
- Test builds come from GitHub: start "Build and test" by hand on `dev`, the file is kept for 3 days
- If a cloud build can't download libraries ("Could not find ..."), Maven Central is refusing at random. Build with
  a temporary Gradle init script that points it to `https://maven-central.storage-download.googleapis.com/maven2/`
- Fix what the check on Hypixel shows
- Then prepare the first release. All planned stages are built

## Not tested on a real device or service

- Everything that comes from Hypixel: the drop messages, profile detection, dye messages (their format
  is unconfirmed) and the item looks from Hypixel's resource pack
- Pickup detection (`pickup/`): whether items on Hypixel carry `id` and `uuid` as expected, and whether the titles of the
  reward chests are right. Chests no longer depend on chat
- The formats of the loot lists, gifts and pet messages, which come from SkyHanni's test texts
- "Off during boss fights": the sidebar text `Slay the boss!` comes from SkyHanni's source and was only
  tried with a made-up sidebar
- The sounds: a cloud session has no sound output, so choice and volume (`RevealSounds`) were never heard
- How smooth the animations are on a real graphics card, now that found items are drawn 13 times for their
  outline
- The outline on Hypixel's own item looks. Items larger than a slot get none
- Whether the side popup covers something important next to other mods' displays
- The mod together with other SkyBlock mods, such as SkyHanni or Skyblocker

## Known bugs and open questions

- The rainbow on Holo cards covers their scene a little, most in the forest. Offered to make it weaker, no
  answer yet. The length of the Holo reveal (4.4 s) and its rays can be tuned too, in `RevealMotion` and `Rays`
- No licence chosen yet, so `fabric.mod.json` says "All-Rights-Reserved". Suggestion: MIT, before the
  first release
- A picked up item counts as a drop even if another player threw it, or if the player takes their own item off an armor
  stand. Such a card can't be removed in the book. Items that arrive in the first 5 seconds on an island are missed
- Museum items without a known source were compared with the wiki on 2026-12-24, except about 120 skins and Century Cakes
- Items that arrive while a menu is open are missed unless chat names them. This can affect Experiment, Fossil and
  Rabbit the Fish. "I have this card" works for them
- The chance of Rabbit the Fish is unknown, so its tier (Rare) is a guess
- The Kuudra chances come from a wiki page marked as unconfirmed, so a tier there may be wrong. Changing a
  chance or tier is safe, changing a card id is not
- Slayer books announced only as "Enchanted Book" can't be matched to a card yet. Idea: compare with
  the item that arrives in the inventory
