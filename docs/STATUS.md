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

- First feedback from the test build is built in: `/cardbook`, 567 instead of 282 cards, a page per dungeon floor and one for
  Master Mode. Next is a new test build, when the owner asks, and the check on Hypixel
- Test builds come from GitHub: start "Build and test" by hand on `dev`, the file is kept for 3 days
- If a cloud build can't download libraries ("Could not find ..."), Maven Central is refusing at random. Build with
  a temporary Gradle init script that points it to `https://maven-central.storage-download.googleapis.com/maven2/`
- Fix what the check on Hypixel shows
- Then prepare the first release. All planned stages are built

## Not tested on a real device or service

- Everything that comes from Hypixel: the drop messages, profile detection, dye messages (their format
  is unconfirmed) and the item looks from Hypixel's resource pack
- Which items from dungeon and Kuudra chests are announced in chat at all. This matters more now, because the
  Uncommon chest items (such as Shadow Assassin Boots) may not be. If too few are, read the opened
  chest instead (see the decision in the plan)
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
- Dragon armor has no cards: a piece drops about 30% of the time. Offered as a set of its own, no answer yet
- The Kuudra chances come from a wiki page marked as unconfirmed, so a tier there may be wrong. Changing a
  chance or tier is safe, changing a card id is not
- Slayer books announced only as "Enchanted Book" can't be matched to a card yet. Idea: compare with
  the item that arrives in the inventory
