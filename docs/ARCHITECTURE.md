# Architecture

Which file does what, for finding things quickly. Update it when files move.

| File or folder | Purpose |
|---|---|
| `gradle.properties` | The mod's version, the supported Minecraft version and all library versions |
| `build.gradle` | Build steps. A compiler warning in our own code fails the build (this is the lint) |
| `src/main/resources/fabric.mod.json` | What Fabric needs to know about the mod. Versions are filled in from `gradle.properties` |
| `src/main/java/.../SkyBlockCardBook.java` | Starting point of the mod, and the mod id |
| `.../chat/ChatParser.java` | Reads drops and profiles from single chat messages |
| `.../chat/LootList.java` | Reads loot that comes as a list of several messages |
| `.../pickup/` | Notices new items in the inventory: `InventoryWatcher` reads it, `PickupDetector` decides what is new. Only reads, never moves anything |
| `.../cards/` | The card list in memory: `CardLibrary` is one activity, `AllCards` all of them. The data is in `src/main/resources/assets/skyblock-card-book/cards/`, one file per activity |
| `src/test/resources/stable-card-ids.txt` | All card ids. An id starts with the page the card was first on, so a card can move to another page and keep its id |
| `.../collection/DropTracker.java` | Decides which drop goes into which profile's collection |
| `.../collection/CollectionStore.java`, `SaveFormat.java` | Saving, backups and restoring collections |
| `.../storage/` | Shared by all saved files: safe writing (`SafeFile`) and the numbered migrations (`Migrations`) |
| `.../settings/` | The settings, their file `config/skyblock-card-book/settings.json`, and the settings screen |
| `.../reveal/RevealQueue.java`, `RevealMotion.java` | Which card is shown when, and how long each part takes. No Minecraft code, so fully unit tested |
| `.../reveal/RevealOverlay.java`, `RevealPainter.java` | Shows the queue over the game. A picture only: it never takes the mouse or keys |
| `.../reveal/RevealSounds.java` | Which Minecraft sound belongs to which moment and tier |
| `.../effect/` | Rays, foil, shine and tilt. `Mesh` draws shapes that Minecraft has no function for |
| `.../reveal/BossFight.java` | Reads the sidebar to see whether the slayer boss is alive |
| `.../book/BookScreen.java`, `BookLayout.java` | The book window, and where everything is in it. `BookLayout.scale` makes the book smaller if it doesn't fit |
| `.../book/DetailsPage.java` | The right page: large card, its details and the total |
| `.../book/BookText.java` | Text that shrinks to fit, and the Magic Find star |
| `.../book/BookContents.java` | Which cards are shown: page, search and filter. No Minecraft code, so fully unit tested |
| `.../book/CardDetails.java` | The texts about a card |
| `.../book/CardLook.java` | What the collection changes about a card: missing, marked, new, frame |
| `.../book/BookTabs.java` | The tabs above the book, one per activity |
| `.../book/Sprites.java`, `BookButton.java` | The mod's own pictures, and buttons in the look of the book |
| `tools/make_textures.py`, `tools/textures/` | Draws all pictures in `textures/gui/sprites`: scenes, cards, book. Change it there, not in the pictures |
| `.../book/CardScenes.java` | Which scene is behind the cards of a page. A new scene also needs a function in `scenes.py` or `places.py` in `tools/textures/` |
| `.../book/CardStyle.java`, `InGameCardStyle.java` | How a card looks, separate from everything else |
| `.../book/CardText.java` | Card name and tier in the game's colours |
| `.../book/CardItems.java` | The item on a card: vanilla item, Hypixel model or player head |
| `.../book/Silhouette.java`, `ItemShapes.java`, `.../mixin/` | Items as a shape in one colour, with a small shader of our own: silhouettes of missing cards and the outline of found ones |
| `src/test/` | Unit tests. `stable-card-ids.txt` lists the card ids that may never change |
| `src/gametest/` | A test in the real game: plays made-up messages, uses the book, takes screenshots |
| `THIRD_PARTY.md` | Source and licence of the card data |
| `reference/early-alpha/` | First design mockup: pictures and source. Not used by the mod |

## Cloud environment

The environment is called `skyblock-card-book`. It allows package registries, `meta.fabricmc.net`,
`maven.fabricmc.net`, `piston-meta.mojang.com`, `piston-data.mojang.com`, `libraries.minecraft.net`,
`resources.download.minecraft.net` `api.modrinth.com` (version lookups),
`discovery.minecraftservices.com`, `textures.minecraft.net` and `hypixelskyblock.minecraft.wiki` (drop chances). It has no keys.
Its setup script installs Java 25 and downloads the libraries once `gradlew` is on the checked-out branch. Maven Central sometimes
answers "not found" for files that exist: run the build again, it keeps what it already has.

## Testing in the real game without a screen

```bash
apt-get install -y xvfb libgl1-mesa-dri mesa-vulkan-drivers
```

```bash
xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew runClientGameTest
```

Screenshots land in `build/run/clientGameTest/screenshots`. Card heads load a moment
later, so wait about 40 ticks. If they show a default face, Minecraft couldn't reach
`textures.minecraft.net`.

**Videos and other pictures** for the owner are recorded in a throwaway copy outside of the project
(`git archive HEAD`), never committed. What works:

- Replace `Util.getMillis()` in the mod's code with a clock that moves 1/30 s for each picture. Don't freeze
  the game's own clock: the game then hangs
- Replace the game test with a script that calls `takeScreenshot` for each picture, draw the mouse pointer
  in afterwards, and join the pictures with `ffmpeg`
- 1920x1080 with GUI scale 4 shows the book at its real size. One second of video takes about 15 to 30
  seconds, so record parts in parallel copies

From 26.3 on, Minecraft numbers keys and mouse buttons differently (the left button is 1, not 0). These numbers
are fixed when the mod is built, so a file built for 26.2 has the wrong keys on 26.3 and the other way round.
Always use the names in `InputConstants`.

## Undocumented parts of the host

| What | Where | Fallback |
|---|---|---|
| Drop message: `RARE DROP!`, `VERY RARE DROP!`, `CRAZY RARE DROP!` or `INSANE DROP!`, then `(3x Item)` or `Item`, then `(+208% ✯ Magic Find)` | `ChatParser` | Not recorded |
| Dye message: `WOW! [RANK] Player found Matcha Dye #12!`, sent to everyone. **Written from memory, not confirmed** | `ChatParser` | Not recorded |
| Pets: `PET DROP! Slug (+168% ✯ Magic Find)`, also `(+1300☘)` or nothing behind the name; `Player has obtained [Lvl 1] Bal!`, sent to others too; `GREAT CATCH! You caught a [Lvl 1] Squid!` | `ChatParser` | Not recorded |
| Chests: `RARE REWARD! Player found a Item in their Obsidian Chest!`, sent to the whole party. **Not confirmed which items are announced, and whether Kuudra chests are** | `ChatParser` | Not recorded |
| Loot lists: a heading (`CRYSTAL NUCLEUS LOOT BUNDLE`, `LAPIS CORPSE LOOT!`, `TREE GIFT`, `BONUS GIFT`), items indented by 4 or more spaces, then a line of `▬`. `CHEST REWARDS` as a heading is **a guess** | `LootList` | Not recorded |
| SkyBlock items have `id` and, if they don't stack, `uuid` in their custom data | `InventoryWatcher` | Picked up items don't count |
| Reward chest menus are called `Wood Chest` to `Bedrock Chest`, `Free Chest` and `Paid Chest` | `InventoryWatcher` | Only what chat announces |
| Gifts: `SWEET! Item gift with Player!`. Diana: `RARE DROP! You dug out a Item!` | `ChatParser` | Not recorded |
| Sidebar line `Slay the boss!` while the slayer boss is alive, `Boss slain!` afterwards. SkyHanni relies on the same text | `BossFight` | Cards are shown during the fight |
| Slayer books are sometimes announced only as `Enchanted Book` | `DropTracker` | In the history without a card |
| `You are playing on profile: Apple (Co-op)`, `Your profile was changed to: Apple`, `Profile ID: <uuid>` | `ChatParser` | Drops go to `unassigned.json` |
| Item looks from Hypixel's resource pack, such as `hypixel_skyblock:item/...` | `cards/*.json`, `CardItems` | A vanilla item, mostly paper |
| The list of drawn things, `guiRenderState` in `GuiGraphicsExtractor` | `mixin/`, `Mesh` | No rays, foil or shine |
| Minecraft draws menu items with the tint -1 and `GUI_TEXTURED_PREMULTIPLIED_ALPHA` in `GuiRenderer.submitBlitFromItemAtlas` | `mixin/` | Missing cards show the normal item, outlines look smeared |
| `RenderPipelines.register` and `GUI_TEXTURED_SNIPPET`, which are private | `RenderPipelinesAccessor` | None: the mod wouldn't start. It only supports the Minecraft version it was built for |
| Items larger than their slot (`oversizedItemBounds`) are drawn without our shader | `GuiRenderStateMixin` | They get no outline |
