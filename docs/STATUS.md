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

- The mod project builds and its tests pass. The mod only writes "SkyBlock Card Book loaded" to the
  log so far

## Next

- Stage 1 in `PROJECT_PLAN.md`
- Look up the current Slayer drop messages and drop data before writing the detection

## Not tested on a real device or service

- That the mod loads in a real game: Minecraft 26.3 with Fabric Loader and Fabric API, then look for
  "SkyBlock Card Book loaded" in the log

## Known bugs and open questions

- No licence chosen yet, so `fabric.mod.json` says "All-Rights-Reserved". Suggestion: MIT, before the
  first release
- Possible source for item looks and the card list: the NotEnoughUpdates item repository on GitHub.
  Check its licence first
- Chat message formats and drop chances still have to be checked against a reliable source
