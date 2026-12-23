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

- Stage 1 is built and works in the real game with made-up messages. It still has to be confirmed on
  Hypixel

## Next

- Stage 2, the reveal, as described in `PROJECT_PLAN.md`. It comes before the check of Stage 1 on Hypixel.
  In this order: settings file and settings screen, queue, side popup, full screen
  - Start it from `DropTracker`, only for drops with a card. Draw cards through `CardStyle`
  - The mod has no settings yet: "Reveal size" and "Off during boss fights" are the first. Their keys
    are stable for ever and need numbered migrations, like `SaveFormat`
  - Still to find out: how to tell that a boss fight is on. `SLAYER QUEST COMPLETE!`, `SLAYER QUEST
    FAILED!` and `NICE! SLAYER BOSS SLAIN!` are known messages. SkyHanni's source is a good reference
    (LGPL: read it, don't copy code)
  - Add the reveal to `BookGameTest` and look at screenshots
- Fix what the check on Hypixel shows

## Not tested on a real device or service

- Everything that comes from Hypixel: the drop messages, profile detection, dye messages (their format
  is unconfirmed) and the item looks from Hypixel's resource pack
- The mod together with other SkyBlock mods, such as SkyHanni or Skyblocker

## Known bugs and open questions

- No licence chosen yet, so `fabric.mod.json` says "All-Rights-Reserved". Suggestion: MIT, before the
  first release
- Slayer books announced only as "Enchanted Book" can't be matched to a card yet. Idea: compare with
  the item that arrives in the inventory
