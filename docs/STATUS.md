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

- Fix what the check on Hypixel shows, then Stage 2 (the reveal) in `PROJECT_PLAN.md`

## Not tested on a real device or service

- Everything that comes from Hypixel: the drop messages, profile detection, dye messages (their format
  is unconfirmed) and the item looks from Hypixel's resource pack
- The mod together with other SkyBlock mods, such as SkyHanni or Skyblocker

## Known bugs and open questions

- No licence chosen yet, so `fabric.mod.json` says "All-Rights-Reserved". Suggestion: MIT, before the
  first release
- Slayer books announced only as "Enchanted Book" can't be matched to a card yet. Idea: compare with
  the item that arrives in the inventory
