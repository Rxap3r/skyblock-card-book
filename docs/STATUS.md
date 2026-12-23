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

- (nothing: setup is finished, there is no mod code yet)

## Next

- Create the Gradle project for Minecraft 26.3 with Java 25, then Stage 1 in `PROJECT_PLAN.md`
- Look up the current Slayer drop messages and drop data before writing the detection
- Real tests are missing: until `gradlew` exists, the "Tests" check only looks at the documents

## Not tested on a real device or service

- (nothing yet)

## Known bugs and open questions

- No licence chosen yet. Suggestion: MIT, before the first release
- `main` is not protected on GitHub until `.github/rulesets/main.json` is imported there (Settings →
  Rules → Rulesets → Import a ruleset). Cloud sessions can't write rulesets. Check with
  `gh api repos/OWNER/REPO/rulesets --jq '.[].name'`: it should list "Protect main"
- Possible source for item looks and the card list: the NotEnoughUpdates item repository on GitHub.
  Check its licence first
- Chat message formats and drop chances still have to be checked against a reliable source
