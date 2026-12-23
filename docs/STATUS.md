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

- Project setup: rules and plan are in place, there is no mod code yet

## Next

- Create the Gradle project for Minecraft 26.3 with Java 25, then Stage 1 in `PROJECT_PLAN.md`
- Look up the current Slayer drop messages and drop data before writing the detection
- Real tests are missing: until `gradlew` exists, the "Tests" check only looks at the documents

## Not tested on a real device or service

- (nothing yet)

## Known bugs and open questions

- No licence chosen yet
- Chat message formats and drop chances still have to be checked against a reliable source
