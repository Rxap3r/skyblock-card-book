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

- Stages 1 and 2 are built and work in the real game with made-up messages. They still have to be
  confirmed on Hypixel

## Next

- Decide on Minecraft 26.2, see "Known bugs and open questions"
- Check Stages 1 and 2 on Hypixel. That needs a test build
- Fix what the check on Hypixel shows
- Then Stage 3, the effects. Its place in the code is `RevealPainter` and `CardStyle`

## Not tested on a real device or service

- Everything that comes from Hypixel: the drop messages, profile detection, dye messages (their format
  is unconfirmed) and the item looks from Hypixel's resource pack
- "Off during boss fights": the sidebar text `Slay the boss!` comes from SkyHanni's source and was only
  tried with a made-up sidebar
- Whether the side popup covers something important next to other mods' displays
- The mod together with other SkyBlock mods, such as SkyHanni or Skyblocker

## Known bugs and open questions

- Minecraft 26.2: the unchanged code builds there with `minecraft_version=26.2` and
  `fabric_api_version=0.161.2+26.2`, and all tests pass, also in the real game. It needs a file of its
  own, because key numbers differ from 26.3 and are fixed when building. Open: support both versions?
- No licence chosen yet, so `fabric.mod.json` says "All-Rights-Reserved". Suggestion: MIT, before the
  first release
- Slayer books announced only as "Enchanted Book" can't be matched to a card yet. Idea: compare with
  the item that arrives in the inventory
