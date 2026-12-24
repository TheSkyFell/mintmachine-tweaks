# Create: Mint & Machine - Pack Tweaks

A NeoForge 1.21.1 mod, made for the Create: Mint & Machine modpack. Mod ID: `mintmachine_tweaks`.

The pack's recipe, tag and tooltip tweaks, read from data files instead of KubeJS scripts, and the pack's own endgame.

- Recipe edit files remove recipes and swap inputs or outputs before the game reads them; Java modules do the pack's recipe scans on the same pass.
- Tag edit files add to any registry's tags as they load (`"@mod"` means every entry of a mod; `add_by_name` matches item names across listed mods; `min_members` drops small groups). Used for the food groups Almost Unified merges and the creative tabs JEI skips.
- Farmer's Delight's and Farm & Charm's cutting boards cut each other's recipes: Farm & Charm's become Farmer's Delight knife recipes, and Farmer's Delight's knife recipes become Farm & Charm ones (byproducts and extra results carry over; extras that only come by chance don't). An input the other board already cuts keeps that board's recipe. With Create: Central Kitchen, the shared recipes also work on a Deployer and Mechanical Saw. (The cooking pots already share their recipes through [Let's Do Addon] Compat.)
- Puts Create Stuff 'N Additions' uncraftable items in `c:hidden_from_recipe_viewers`, adds the Chipped and Rechiseled workbenches back to JEI, gives Cataclysm's Ring of Grudged its bonus in the shared Ring slot (Accessories; Curios up to 1.4.1), and adds gray tooltip lines from tooltip files (client).
- A loot modifier type, `mintmachine_tweaks:strip_items`, takes listed items out of all loot: chests, mob drops, fishing, archaeology, and items other mods' loot modifiers added. The pack uses it to take an item out of the game without changing the mod that adds it.
- With BRNQuest, an existing world takes the pack's updated quest book when it starts. BRNQuest itself copies the pack's book (`config/brnquest/workspace`) only into a world that has none, so after a pack update a world kept the old book until someone ran `/brnquest author deploy --replace` and `/brnquest author reload`. Pack Tweaks runs those two commands when the world starts, but only when the pack's book changed since the world last took it, so quest edits made in game stay until the pack's own book changes. BRNQuest keeps the replaced copy in the world's `brnquest-backups` folder; player progress is kept. The world remembers which book it took in `data/mintmachine_tweaks_quest_book.txt`.
- Dynamic Lantern 2.0.0 gives each player its Lantern slot once through Curios and once through Accessories. With the Accessories Compatibility Layer both land on the same slot, so players had two Lantern slots. Pack Tweaks skips the Curios one when the layer is installed (one slot, from Dynamic Lantern's Accessories side).
- (1.4.5) The Aether 1.5.10's Invisibility Cloak only turns its invisibility off while it is still worn, so taking it off left the player invisible (no light from held or worn lanterns, no worn items shown) until a potion effect changed. Taking the cloak off now makes the player visible again, unless an Invisibility effect says otherwise.
- (1.4.5) The Aether's tool debuff made non-Aether tools mine Aether blocks at a bare hand's speed number, but as the right tool they still broke blocks about three times faster than a bare hand. Debuffed tools now take exactly as long as a bare hand; the block still drops what the tool would get.
- (1.4.6) Botania's Invisibility Cloak gave Invisibility for Integer.MAX_VALUE ticks (shown as about 29,826 hours) and kept it after the cloak came off: Botania marks its effect with amplifier -42, which Minecraft 1.21 clamps to 0, so its removal check never matched. The effect is now infinite while the cloak is worn and is taken away when the cloak comes off or runs out of mana (a leftover 29,826-hour one too).
- With Create and Accessories, anything in the pack's Goggles slot (Engineer's, Aviator's or Pressure Goggles) counts as Create goggles. Create and the Aeronautics Curios compat mod already count the first two in accessory slots; the Pressure Goggles counted only as a helmet.
- Twilight Forest 4.8.3345 and older register their game rules on background threads at the same time, which now and then fails and crashes the game later when the rule is used. Pack Tweaks registers them on the main thread instead, as newer Twilight Forest versions do themselves (it does nothing with those).

- **(1.5.0) The endgame**, for the pack's final quest chapter, The Master Mint:
  - Five Seals (`seal_of_the_machine|stars|arcane|frontier|hearth`), one for each group of the quest book, a Sovereign Blank and an Unfinished Sovereign. Their recipes, and the Master Mint (a Create sequenced assembly: the five Seals, molten gold, a press), are the pack's data (`kubejs/data/mintmachine/recipe/endgame/`).
  - **The Sovereign**: the first player to hold it strikes it. It becomes a half-size statue of that player in their own skin, on a gold plinth engraved with their name and the in-game day (plain gold before it's struck), and keeps that when broken and picked up. Striking one earns the "Mint & Machine" challenge, tells everyone on the server (`announce`) and puts the creative items' recipes in the player's recipe book.
  - **Creative recipes**: the type `mintmachine_tweaks:sovereign_crafting` is a shaped crafting recipe that works only for a player who has struck a Sovereign, at a crafting table or the inventory grid (vanilla's or FastWorkbench's, shift-click included). Machines and other grids never see it match. It works in single player only; on a dedicated server (where the condition `mintmachine_tweaks:creative_recipes` leaves the recipes out) and in a world opened to LAN it needs `creative_recipes_in_multiplayer`. Items those recipes make say so in their tooltip.
  - An advancement tab, The Master Mint. Settings: `config/mintmachine_tweaks/endgame.json`.
- **(1.6.0)** Boss trophies and boss edit files (boss bars, health and experience for any mob) moved to their own mod, [Boss Trophies](https://github.com/TheSkyFell/boss-trophies) (`boss_trophies`); their data files now go in `boss_trophies/boss_edits/`. The Master Mint's Trophy Hunter advancement shows when Boss Trophies is installed.
- **(1.7.0) Terrain switches.** The pack ships Tectonic and Streams Reflowing switched off. Each one is switched with its own setting: `"mod_enabled"` under `general` in `config/tectonic.json`, and `streamDimensions` in `config/streamsreflowing.properties` (blank = off, `minecraft:overworld` = on; `generateStreams=false` also counts as off). Pack Tweaks makes the rest of the pack follow, with two built-in data packs decided at start-up:
  - `classic_overworld`: the pack's own Overworld terrain (the `minecraft:overworld` noise settings, until now a KubeJS data file), loaded only while Tectonic is off or not installed. With Tectonic on it would replace Tectonic's terrain.
  - `streams_off`: loaded while Streams Reflowing is installed but off. It puts Minecraft's water and lava springs back (Streams Reflowing turns them off whatever its settings) and turns its five biome modifiers into no-ops.
  - Restart after switching. Only land generated afterwards changes, so decide before creating a world; switching in an existing world leaves seams where old and new land meet. Existing worlds take the `classic_overworld` pack by themselves.
- **(1.7.1)** Farmer's Delight's cutting-board tools such as "any axe" (its item-ability ingredient) listed their items by checking every item in the game, once per recipe; JEI's cutting board page did that for each of this pack's ~380 such recipes, about 6.5 s of every world join. The list is now worked out once per ability and dropped when tags reload. Which tools a recipe accepts is unchanged.
- **(1.8.0) TaCZ gun packs from CurseForge.** TaCZ (Timeless and Classics Zero) also loads gun packs from the `shaderpacks` and `resourcepacks` folders, after its own `tacz` folder. The CurseForge app installs gun packs that a modpack lists (they are "Customization" projects) into `shaderpacks`, so the pack can reference a gun pack from CurseForge instead of copying it into its overrides. Only zip files with a `gunpack.meta.json` at their root count; shader packs and resource packs are left alone. A gun pack already in `tacz` (same file name or pack name) loads once. TaCZ itself reads each pack, for the client's assets and the server's data alike.
- **(1.10.0) The /firearms command.** Operators (permission 2) switch TaCZ's block effects at once, saved in TaCZ's `config/tacz-common.toml`: `/firearms blockbreaking on|off` (`ExplosiveAmmoDestroysBlock` and `DestroyGlass`), `/firearms burning on|off` (`IgniteBlock` and `ExplosiveAmmoFire`). `/firearms blastingprotocol on|off` sets a switch in `config/mintmachine_tweaks/firearms.json` and reloads the data packs; recipes with the condition `{"type": "mintmachine_tweaks:firearms_setting", "setting": "blasting_protocol"}` load only while it is on. `/firearms` alone shows the switches.
- **(1.11.0) TaCZ items that no recipe makes are left out of JEI.** TaCZ lists every gun, round, attachment and ammo box of every gun pack; JEI now keeps only the ones some recipe makes (compared by JEI's own entry, so recipes turned back on bring their items back after a reload). Off with `"jei_hide_uncraftable": false` in `config/mintmachine_tweaks/firearms.json` (each player's own file; an older file gets the new switch written in).
- **(1.12.0) Ponder opens on the hovered gun's or round's own lesson.** Every TaCZ gun is one item and every round another, so Ponder lists all their lessons together and used to start at the first. Pack Tweaks now turns the lesson screen to the one whose id ends in the gun's `GunId` or the round's `AmmoId` (`firearms_gun_<id>`, `firearms_ammo_<id>`, with `:` written as `_`), from JEI, quest books or anywhere else Ponder is opened on the item. Client only.
- **(1.12.1) A broken block inventory no longer crashes Split the Atom's radiation scan.** The scan reads every block inventory near players and mobs; a block whose item handler had no inventory behind it stopped the server on each load. Such a block is now skipped and named in the log (block, position, dimension) once per game start. Everything else is scanned as before.
- **(1.12.2) Broken chests and Meadow's cookpot no longer crash hoppers, funnels and other mods.** A chest with nothing behind its item handler (vanilla, Quark, Vanilla Backport copper) now counts as having no inventory for every mod that asks, and is named in the log (block, position, dimension) once per game start. Let's Do: Create Filter reads a sixth slot of Meadow's cookpot and cooking frame, which have five; that slot is now empty, so a hopper or chute below them is safe.
- **(1.12.3) The backpack tab opens a backpack worn in an accessory slot.** Yukami's Sophisticated Backpack Tab does nothing when it finds two matching backpacks, and with Accessories' Curios layer a worn one is listed twice, by Accessories and by Curios. The Curios repeat is now skipped; two identical worn backpacks still count as two. Client only.
- **(1.13.0) Storage after netherite.** With Sophisticated Storage and Sophisticated Backpacks, the pack's three paths go on from netherite. Every step has a chest, barrel, tank and backpack, an item that upgrades placed storage, and (up to the third step) a stack upgrade.

  | Path | 380 slots | 480 slots | 595 slots | 695 slots |
  |---|---|---|---|---|
  | Tech | Noctite | Martian Steel | Tungsten | Shadow Steel |
  | Boss | Witherite | Cursium | Ignitium | |
  | Magic | Elementium (Botania's) | Terrasteel (Botania's) | Gaia (Botania's) | Awakened Supremium |

  Chests have 7, 8, 10 and 10 upgrade slots, backpacks 9, 10, 10 and 10, and tanks hold 256, 384, 512 and 768 buckets a block; `config/mintmachine_tweaks-storage-server.toml` changes these. Crafting a step keeps the contents. Elementium starts from netherite: nothing makes Botania's Manasteel storage any more, but what players have stays and still goes on to Elementium. Shadow Steel gets a recipe (Create has none). Storage of a metal whose mod is missing stays in the world; it only has no recipes. Without the Sophisticated mods this part does nothing (the log then lists 16 barrel models it can't read, which does no harm). Pictures, models, recipes, loot, tags and names are written by `tools/generate_storage.py`.
- **(1.12.4) Accessories slots behave like Curios slots for Curios mods.** Through Accessories' Curios layer every item counted as fitting every slot, so Quark's Totem of Holding put worn items back into the wrong slots after a death; items now only go where they fit. A worn Sophisticated backpack is listed once for every add-on, not only for the backpack tab, so air and mana in it no longer count double (this replaces 1.12.3's tab fix). A right-click opens Botania's backpacks without also putting them on, and puts on Curios items that check the player again: Ars Elemental's focuses and bangles, Relics' Cut Glass Boot and Ring of the Seven Deadly Sins, Witchery's Hag's Ring.
- **(1.9.1) Gun balance files combine.** Balance files are applied in order of their `"priority"` (a number, default 0), then their id, and a later file's fields override an earlier one's gun by gun, so a server's own file only needs the numbers it changes (for example one written by a KubeJS script with `ServerEvents.generateData`). The log says how many files were read.
- **(1.9.0) TaCZ gun balance.** Data files `mintmachine_tweaks/gun_balance/*.json` set TaCZ guns' numbers as TaCZ loads its gun data, before it parses them and before it sends them to players, so the server and every client agree and `/reload` re-reads them; the gun packs' files are not changed or copied. `"guns"`: gun id → `damage` (the bullet's damage; its distance fall-off bands are scaled by the same factor; for a shotgun the whole shot), `armor_ignore`, `head_shot_multiplier`, `melee_damage` (the stock or bayonet hit, where the gun has one) and `explosion_damage` (the blast, where the round explodes). The gun's data file is `<namespace>:<path>_data`, as in TaCZ's packs. `"boss_bullet_multiplier"` (default 1) and `"boss_tag"` (default `c:bosses`): TaCZ bullet damage (damage type tag `tacz:bullets`) to an entity in that tag is multiplied by it. The log reports how many guns were balanced.

**Settings:** data files: `mintmachine_tweaks/recipe_edits/`, `mintmachine_tweaks/tag_edits/` (data), `mintmachine_tweaks/tooltips/` (assets)

Taking an item out of loot needs two files in a datapack (or `kubejs/data`):

```json
// data/<namespace>/loot_modifiers/disabled_items.json
{"type": "mintmachine_tweaks:strip_items", "conditions": [], "items": ["relics:astral_satchel"]}

// data/neoforge/loot_modifiers/global_loot_modifiers.json
{"replace": false, "entries": ["<namespace>:disabled_items"]}
```

NeoForge runs loot modifiers in the order of that list, and a datapack's entries come after the mods' own, so the item is removed after other mods add it. Ids of items that aren't registered are ignored. To take the item out of tags as well, NeoForge tag files take `"remove": [...]`.

## Reporting a problem

Open an issue at [TheSkyFell/mintmachine-tweaks/issues](https://github.com/TheSkyFell/mintmachine-tweaks/issues/new/choose). The form asks for the mod and NeoForge versions and a link to the game log (`logs/latest.log`) or crash report.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. GitHub Actions builds every push; the latest jar and build log are pushed to the `ci-output` branch and attached to each run as an artifact.

The plain-Java rules have unit tests (`./gradlew test`, also run by `build`).

Other mods' classes come from `stubs/`: compile-only stand-ins whose signatures are copied from the exact versions in the modpack. They are never packaged, and CI fails if a stub class ends up in the jar. If a mod this depends on changes its API, update the matching stub.

MIT-licensed (`LICENSE`). Moved here from [TheSkyFell/mint-machine-mods](https://github.com/TheSkyFell/mint-machine-mods), with its history.
