# Primal Magick Extended

An add-on for [Primal Magick](https://github.com/daedalus4096/PrimalMagick) on Minecraft 26.1.2 / NeoForge.
It requires Primal Magick and extends it; Primal Magick itself is never modified.

This mod targets the official Minecraft 26.1 release of Primal Magick (7.0.0-beta or later, NeoForge 26.1.2.126 or
later). It no longer works with the earlier private 26.1 port at https://github.com/claviger/PrimalMagick.

## Features

### Familiars
- **Familiar Collar** (Ritual Magick, expert tier): a ritual crafted from the Summon, Creature and Infernal
  runes plus a bone, a feather and a raw fish, with a ritual bell and an incense brazier nearby. Requires expert ritual casting, those three runes, and the
  Polymorph and Healing spell payloads. Use it on a pet that is tamed by you (wolf, cat, parrot, horse, donkey, mule, llama,
  nautilus, zombie nautilus, or a fox that trusts you) to bind it as your familiar.
- **Find Familiar** (Sorcery, 2 theories after the collar): a spell payload that summons your familiar if it
  is absent and dismisses it if it is present, with Polymorph's animation and sound.
- A familiar can never be hurt: any damage dismisses it instead, with no drops. Its name, collar and data
  travel with you, across death, dimensions and relogs.
- While your familiar is in play within 32 blocks, you gain a modest mana discount of about five percent (a little over two levels of Mana Efficiency).
- You keep one familiar at a time; binding another releases the first unharmed as an ordinary pet.

Everything is documented in the Grimoire.

### Portals
- **Portal Travel** (Manaweaving, expert tier, after Expert Manaweaving and the discovery of Infernal): Portal
  Catalysts in all 16 dye colours, crafted two at a time at an Arcane Workbench from infernal essence shards,
  ender pearls, ender eyes and a dye. Any catalyst can be recoloured in an ordinary crafting table by combining it
  with a dye.
- **Making a portal**: build a closed frame from a single full-block material, in any plane and of any shape,
  holding up to 900 portal blocks. Use a catalyst on an empty spot inside it and the frame fills with portal of
  that colour.
- **Linking**: two portals link when they have the same colour and the same frame material and are within range
  (100 blocks without runes). Each portal links to only one other. A linked portal is lit; an unlinked one stays
  dark. Stand in a lit portal for 80 ticks (4 seconds) to travel to its partner; in creative mode the vanilla
  creative portal delay applies instead. The loading screen during travel is tinted with the portal's colour.
- **Runes** are placed on any face of a frame block and count for the portal whose frame they touch; a rune on
  either end of a pair applies to both. They are crafted at an Arcane Workbench and each needs its own research
  in Runeworking. A broken rune drops its item; an explosion may destroy it, as with most blocks.

  | Rune | Research | Effect |
  |---|---|---|
  | Enhancer Rune | Portal Enhancer Runes (expert) | Range of 1,000 blocks |
  | Strong Enhancer Rune | Strong Enhancer Runes (master) | Range of 10,000 blocks |
  | Infinity Rune | Infinite Enhancer Runes (master) | Unlimited range |
  | Gate Rune | Gate Runes (supreme) | Links across dimensions; Nether X and Z coordinates count ×8 for range |
  | Haste Rune | Haste Runes (supreme) | Travel takes 1 tick instead of 80 |

- **Arrival point**: sneak-use a portal block with an empty hand to make that block the portal's arrival point.
- **Breaking** a frame block (other than replacing it with the same material) collapses the portal and drops one
  catalyst of its colour at the arrival point.
- **Redstone**: by default a powered portal goes dark. This can be changed in the config (see below).
- A portal linked to the Nether occasionally spawns zombified piglins, and one linked to the End occasionally
  spawns endermen, at vanilla Nether portal odds.

Portal gameplay options are per world, in the `[portals]` section of
`serverconfig/primalmagickextended-server.toml`; the sound options are per player, in
`config/primalmagickextended-client.toml`. Both can also be edited from the Mods screen; the per-world options only while playing a single-player or
LAN-hosted world.

| Option | Default | Meaning |
|---|---|---|
| `unlimitedRange` | `false` | Portals link regardless of distance. |
| `alwaysInterdim` | `false` | Portals link across dimensions even without a Gate Rune. |
| `alwaysHaste` | `CREATIVE` | `YES`: every player travels instantly. `NO`: only Haste Runes speed travel up. `CREATIVE`: players in creative mode use the vanilla creative delay. |
| `privatePortals` | `false` | Portals link only if both were built by the same player. Useful for servers. |
| `redstone` | `OFF` | `OFF`: a powered portal goes dark. `ON`: a portal is lit only while powered. `NONE`: redstone has no effect. |
| `defaultRange` | `100` | Range in blocks without an Enhancer Rune. |
| `rangeWithEnhancer` | `1000` | Range in blocks with an Enhancer Rune. |
| `rangeWithStrongEnhancer` | `10000` | Range in blocks with a Strong Enhancer Rune. |
| `isWhitelist` | `false` | Whether `filteredBlocks` is a whitelist (`true`) or a blacklist (`false`). |
| `filteredBlocks` | `[]` | Block ids allowed or refused as frame material, e.g. `"minecraft:stone"`. |
| `muteAmbientSounds` (client) | `false` | Mute the ambient portal sounds. |
| `muteTeleportSounds` (client) | `false` | Mute the teleport sounds. |

Everything is documented in the Grimoire: Portal Travel under Manaweaving, and the five rune entries under
Runeworking once Portal Travel is known.

### Generated Affinities
Blocks added by biome mods (Biomes O' Plenty, Terralith and the like) have no Primal Magick affinity, so they
break down to nothing. Whenever the server loads its data (at start-up and on `/reload`), every block item that has
no affinity and no recipe gets one worked out from what it is and where world generation puts it, and Primal Magick
treats it like one from a data pack. Crafted blocks made from these (planks, slabs of sandstone, ...) then get
affinities through Primal Magick's usual recipe scan.
- **What it is** picks a vanilla block to start from: block tags (`#minecraft:logs`, `#minecraft:leaves`,
  `#minecraft:sand`, ...), then the block's class, then how world generation uses it (tree trunk, foliage, ground),
  then its name. A redwood log starts from the oak log, a new flower from the dandelion.
- **Where it generates** adjusts that: Nether plants lose sun and gain infernal and moon, End plants gain void and
  moon, cave plants trade sun for moon, plants in or by water gain sea, and biome tags of the biomes it generates in
  add sea (ocean, river, beach, swamp), sun (desert, badlands, savanna, dry), sky (snowy, icy, mountain) or moon
  (spooky, dead, mushroom, magical).
- Saplings and other items dropped by worldgen blocks, stripped logs, and buckets of worldgen fluids follow their
  source.
- Crafted blocks made from these whose recipe share rounds down to nothing (slabs, buttons, stairs of a weak
  material) get 1 of each source of their ingredients instead, as Primal Magick's own data does for the oak slab.
- An affinity from a data pack always wins; generated ones only fill gaps.
- Primal Magick's `/pm affinities lint` and `/pm affinities generateDatapack` still list items whose only affinity
  is a generated one, since those are what a data pack still needs to cover, and `/pm affinities explain` says when
  an item's affinity is generated.
- Each run writes a report of every generated affinity and the reasons for it to
  `primalmagickextended/generated_affinities.md` in the game (or server) directory, and the entries in Primal Magick's
  data pack format to `generated_affinities.json` beside it, ready to copy into a data pack and adjust.

### Dungeons
Integration with When Dungeons Arise (WDA). Nothing happens unless WDA is installed.
- **Safe zone.** Dungeons are sorted into five tiers by how hard their mobs are, and harder tiers can't start near
  world spawn: by default tier 1 anywhere, tiers 2-3 from 1,000 blocks, tier 4 from 2,000 and tier 5 (Heavenly
  Challenger, Aviary) from 3,000. Other dimensions measure from (0,0). Only newly generated chunks are affected, and
  `/locate` and explorer maps agree with what generates. They remember their answers until the world restarts, so
  after changing a radius or moving the world spawn (`/setworldspawn` moves the safe zone's centre), restart before
  trusting `/locate`.
- **No blimps.** WDA's small blimp never generates.
- **Magical loot.** WDA chests and vaults also roll Primal Magick loot for their tier: essence, notes, runes, wand
  parts, spell scrolls, culture books and enchanted gear. Treasure chests roll it twice. Anything that needs research
  to be useful (Forbidden essence, Hexium and primalite ingots, crystals, runes) only appears for a player who has
  that research, and a useful substitute appears otherwise. Each rune needs its own rune research, so until you've
  learned a few, expect unattuned runes and essence more often than named runes. The player who opens the chest is
  the one who counts; a chest broken before anyone opens it gets the substitutes. Tier 5 chests can hold hints of
  something Hallowed, but never anything that reveals it. Tables WDA uses mostly for barrels (Shiraz Palace's gardens,
  for one) get nothing extra.
- **Magical mobs.** In tier 3-5 dungeons, mobs from spawners and trial spawners, and the mobs placed with the
  dungeon itself, can gain affixes: Rending or Lifesteal weapons, Warded armour (Magick Protection), Enderlocking
  hits, and telegraphed Earth, Sea, Sky, Blood, Void or Sunfire spells (Sunfire only in the Nether-built Foundry and
  Kisegi Sanctuary). Tier 3 mobs sometimes get one affix, tier 4 one or two, tier 5 two. Named mini-bosses get an
  extra roll, and only mini-bosses in tier 4-5 dungeons can be Spellbreakers, whose hits can inflict Mana Impedance.
  Spell projectiles arc like arrows and can be dodged by moving; tier 5 Stormlords cast Sky bolts that can't, so break
  line of sight while they wind up. An affixed mob is named after its first affix (for example "Voidcaller Wither
  Skeleton"); a mini-boss keeps its own name and gets the affix in brackets. Mobs named "Dinnerbone" or "Grumm" (Shiraz
  Palace's upside-down skeletons) keep their names untouched. Because every affixed mob has a name, the server log
  gets a "Named entity ... died" line each time one dies, which a spawner farm makes noisy. Gear an affix enchants
  never drops.
- **Spell damage.** Each spell's damage to players is set for Normal difficulty and scaled like other mob damage:
  about half on Easy, 1.5 times on Hard (a tier 5 Voidcaller does 13 on Normal and 19.5 on Hard). Void and Blood
  spells ignore armour points, which is what Magick Protection is for. Dungeon spells don't hurt other mobs, but they
  do hurt your tamed pets and Primal Magick companions, with Primal Magick's normal spell damage. A spell that hits a
  mount nobody owns (a pig, a strider) does nothing, so the mount shields its rider.
- **Drops.** When a player kills them, tier 3-5 dungeon mobs also drop relic fragments and essence. A mob riding
  another counts as one with its mount: only the one with the most possible affixes gets affixes and drops. Spawner mobs
  count every time, so a spawner farm in a tier 3-5 dungeon keeps giving these drops.
- **Exploration knowledge.** Finding a tier 3 dungeon for the first time teaches 1 observation, tier 4 two, and
  tier 5 a theory. This rides on WDA's own "find" advancements, which are earned once, so it needs First Steps done
  first: a dungeon found before that never pays out.
- **WDA fixes.** Six WDA loot tables that WDA's chests and barrels name but WDA doesn't ship get real loot, so those
  containers no longer generate empty. Seven WDA advancements are replaced with working copies: five fail to load on
  26.1 (old icon format), Find Fishing Hut's parent doesn't exist, and Find Mechanical Nest sits under the blimp
  advancement, which can't be earned now that blimps never generate. Those two move under WDA's root. The advancement
  fixes only need WDA, so they apply even with the dungeons feature off.

### Commands
Game master permission, usable from the console. `[players]` defaults to whoever runs the command, so from
the console a player must be named. `/pmx` is an alias for `/primalmagickextended`.
- `/primalmagickextended familiar summon [players]`: call a dismissed familiar back.
- `/primalmagickextended familiar dismiss [players]`: send a familiar in the world away (the bond is kept).
- `/primalmagickextended familiar clear [players]`: remove the bond, as if none had ever been made. A familiar
  in the world reverts to an ordinary, still-loyal pet; a dismissed one is called back first as an ordinary pet,
  so no pet is lost.

### Configuration
Whole features can be turned off in the `[features]` section of `config/primalmagickextended-common.toml`, which
applies to the whole installation (every world, and the server on a dedicated server). All are on by default:

```toml
[features]
	familiars = true
	portals = true
	generated_affinities = true
	dungeons = true
```

- `familiars`: the Familiar Collar ritual and the Find Familiar spell.
- `portals`: Portal Travel, the portal catalysts and the five portal runes.
- `generated_affinities`: affinities worked out for natural blocks that have none (see Generated Affinities).
- `dungeons`: the When Dungeons Arise integration (see Dungeons).

A disabled feature's Grimoire entries and recipes are not loaded: they do not appear in the Grimoire (not even as
upcoming research or on other entries' pages) or in the Arcane Workbench or crafting table recipe books, even for
players who had researched them, and the Find Familiar spell is no longer offered at the Spellcrafting Altar.
Changes take effect after restarting the game or server. Turning a feature off does not remove anything already in a
world: its blocks, items and creatures stay registered, keep working, and remain available from the creative menu
and `/give`. On a dedicated server, the server's setting applies to every player.
Turning off `generated_affinities` stops the generation; blocks that only had a generated affinity have none again.

The dungeons feature has per-world settings in the `[dungeons]` section of the server config
(`serverconfig/primalmagickextended-server.toml` in the world folder): `radiusTier1` to `radiusTier5` (safe-zone
radii in blocks), `centerOnWorldSpawn`, `mobMagic`, `spellDamageScale` and `explorationRewards`. Radius and centre
changes apply to newly generated chunks at once, but `/locate` and explorer maps only see them after a restart, and
the same goes for moving the world spawn with `/setworldspawn`.
`spellDamageScale` multiplies spell damage to players before the difficulty scaling. Turning `mobMagic` off stops
new mobs from being marked, and at once stops the casting, on-hit effects and spell damage rules of mobs that already
have affixes, a cast that is winding up included. Their names, enchanted gear and fire resistance stay. Turning it
back on takes effect at once too.

Dungeon tiers come from the structure tags `primalmagickextended:wda/tier_1` to `wda/tier_5`, so a data pack can move
a structure to another tier. That moves its safe-zone radius and the tier its mobs get (their affixes and drops), but
not its chest loot or its exploration reward, which follow the mod's built-in tier list.

## Credits

Portal mechanics and textures are adapted from [Custom Portals](https://github.com/Palyon-dev/CustomPortals) by
Palyon (MIT licence), ported to NeoForge by Claviger.

## Building

1. Build Primal Magick first, in its own checkout:
   ```
   cd ~/src/PrimalMagick && ./gradlew clean :common:jar :neoforge:jar --no-configuration-cache
   ```
   Exactly one `primalmagick-common-*.jar` and one `primalmagick-neoforge-*.jar` must be present in that
   checkout's `common/build/libs` and `neoforge/build/libs`; the PMX build checks this and tells you what to do.
2. Point this project at that checkout with `primalmagick_dir` in `gradle.properties` (default
   `C:/Users/grant/src/PrimalMagick`), or pass `-Pprimalmagick_dir=/path/to/PrimalMagick`, or set it in
   `~/.gradle/gradle.properties`.
3. Build: `./gradlew build`. The mod jar is `neoforge/build/libs/primalmagickextended-neoforge-26.1.2-<version>.jar`.
   Use `./gradlew clean build` for releases; the newest jar in `neoforge/build/libs` is the current one.

At runtime the mod needs Primal Magick and Common Networking installed alongside it.

## Development

- `./gradlew :neoforge:runClient`, `:neoforge:runServer`: dev runs with Primal Magick loaded from its built jar.
- `./gradlew :neoforge:runData`: regenerate `neoforge/src/generated/resources` (lang, models, recipes,
  research entries, tags, affinities, cat variants, loot tables, loot modifiers, dungeon affixes, test instances).
  Commit the output.
- `./gradlew :neoforge:runGameTestServer`: run the automated game tests (only this mod's namespace runs,
  via vanilla's `--tests primalmagickextended:*` selector).

The layout, conventions and service pattern mirror Primal Magick's: `common` holds platform-neutral code,
`neoforge` holds the loader-specific code, registry holders end in `PMX`, localization lives only in the
generated `en_us.json`, and every data file comes from datagen, except the seven When Dungeons Arise advancement
fixes in `common/src/main/resources/data/dungeons_arise/advancement/`, which are hand-edited copies of WDA's own
files. Platform code under `neoforge/.../platform/registries/AbstractRegistryServicePMXNeoforge.java` is adapted
from Primal Magick (MIT).

## License

MIT, like Primal Magick. See `LICENSE`.
