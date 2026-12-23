# Architecture

Which file does what, for finding things quickly. Update it when files move.

| File or folder | Purpose |
|---|---|
| `gradle.properties` | The mod's version, the supported Minecraft version and all library versions |
| `build.gradle` | Build steps. A compiler warning in our own code fails the build (this is the lint) |
| `src/main/resources/fabric.mod.json` | What Fabric needs to know about the mod. Versions are filled in from `gradle.properties` |
| `src/main/java/.../SkyBlockCardBook.java` | Starting point of the mod, and the mod id |
| `src/test/java/.../ModMetadataTest.java` | Checks that the mod id never changes and that Fabric can start the mod |
| `reference/early-alpha/` | First design mockup: pictures and source. Not used by the mod |

## Cloud environment

The environment is called `skyblock-card-book`. It allows package registries, `meta.fabricmc.net`,
`maven.fabricmc.net`, `piston-meta.mojang.com`, `piston-data.mojang.com`, `libraries.minecraft.net`,
`resources.download.minecraft.net` and `api.modrinth.com` (version lookups). It has no keys.
Its setup script installs Java 25 and downloads the libraries once `gradlew` is on the checked-out branch. Maven Central sometimes
answers "not found" for files that exist: run the build again, it keeps what it already has.

## Undocumented parts of the host

| What | Where | Fallback |
|---|---|---|
