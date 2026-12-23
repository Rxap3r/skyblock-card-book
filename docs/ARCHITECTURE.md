# Architecture

Which file does what, for finding things quickly. Update it when files move.

| File or folder | Purpose |
|---|---|
| `reference/early-alpha/` | First design mockup: pictures and source. Not used by the mod |

There is no mod code yet.

## Cloud environment

The environment is called `skyblock-card-book`. It allows package registries, `meta.fabricmc.net`,
`maven.fabricmc.net`, `piston-meta.mojang.com`, `piston-data.mojang.com`, `libraries.minecraft.net`,
`resources.download.minecraft.net` and `api.modrinth.com` (version lookups). It has no keys and no
setup script yet: add one once the first Gradle build has worked.

## Undocumented parts of the host

| What | Where | Fallback |
|---|---|---|
