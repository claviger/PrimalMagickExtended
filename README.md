# Primal Magick Extended

An add-on for [Primal Magick](https://github.com/daedalus4096/PrimalMagick) on Minecraft 26.1.2 / NeoForge.
It requires Primal Magick and extends it; Primal Magick itself is never modified. If When Dungeons Arise is
installed too, it ties the two together (see Dungeons).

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

### Dungeons (When Dungeons Arise)
Integration with [When Dungeons Arise](https://modrinth.com/mod/when-dungeons-arise) (WDA), built and tested against
WDA 2.1.71 for 26.1.2. WDA is optional: without it this feature does nothing at all.

WDA's dungeons are great, but out of the box the hardest ones can generate right next to world spawn, its blimps get
everywhere, its mobs fight like vanilla mobs, and its loot knows nothing about Primal Magick. This feature fixes that
in five parts:

1. A **safe zone** keeps the harder dungeons away from world spawn, and blimps never generate.
2. **Magical loot**: WDA's chests and vaults also roll Primal Magick loot, filtered by what the player who opens them
   has researched.
3. **Magical mobs**: mobs in tier 3-5 dungeons can roll affixes, from enchanted gear to telegraphed spells.
4. **Exploration knowledge**: finding a tier 3-5 dungeon for the first time teaches you something.
5. **WDA fixes**: a few WDA chests that generate empty and advancements that don't load on 26.1 are repaired.

#### Tiers
Everything keys off a dungeon's tier. I set the tiers by reading every dungeon's spawners, trial spawners and placed
mobs and asking how dangerous they are, so a tier is about how hard the fight is, not how big the build is.

| Tier | Dungeons | Starts at least | Mob affixes |
|---|---|---|---|
| 1 | Fishing Hut, Wishing Well, Lighthouse, Ceryneian Hind, Typhon, Merchant Campsite, Monastery | anywhere | none |
| 2 | Abandoned Temple, Jungle Tree House, Bathhouse, Illager Campsite, Illager Galley, Illager Corsair, Illager Windmill, Mushroom House, Mushroom Village, Bandit Village | 1,000 blocks | none |
| 3 | Mushroom Mines, Greenwood Pub, Thornborn Towers, Undead Pirate Ship, Bandit Towers, Scorched Mines, Plague Asylum, Mining Complex, Illager Fort, Coliseum | 1,000 blocks | 40% chance of one |
| 4 | Infested Temple, Keep Kayra, Kisegi Sanctuary, Foundry, Shiraz Palace, Heavenly Rider, Heavenly Conqueror, Mechanical Nest | 2,000 blocks | one, 30% chance of a second |
| 5 | Heavenly Challenger, Aviary | 3,000 blocks | two |

The distances are defaults and can be changed per world (see Dungeon settings below).

#### Safe zone and blimps
When the world generator tries to start a WDA dungeon in a chunk, the mod checks how far that chunk is from the
centre of the safe zone. If it's closer than the dungeon's tier allows, the dungeon is refused and the generator moves
on to whatever structure it would have tried next, so the spot isn't wasted. The centre is the world spawn in the
overworld and (0,0) in other dimensions. WDA's small blimp is refused everywhere.

- Only newly generated chunks are affected. Dungeons that already exist stay where they are.
- `/locate` and explorer maps use the same check, so they agree with what generates. They remember their answers
  until the world restarts, though, so after changing a radius or moving the world spawn (`/setworldspawn` moves the
  safe zone's centre), restart before trusting `/locate`.

#### Magical loot
Every WDA chest and vault table also rolls a Primal Magick table for its dungeon's tier. Treasure chests and vaults
roll it twice. Higher tiers roll better things:

| Tier | What can turn up |
|---|---|
| 1 | Essence dust, relic fragments |
| 2 | More dust, observation notes, relic fragments, power 1 spell scrolls, iron and gold wand caps, unattuned runes |
| 3 | Essence shards, observation and theory notes, humming artifacts, wand cores, apprentice wand gems, power 2 spell scrolls, Forbidden culture books, Forbidden essence dust, runes, primalite ingots |
| 4 | More shards, theory notes, mystical relics, better wand cores and caps, adept wand gems, enchanted primalite gear, power 3 spell scrolls, Forbidden essence shards, essence crystals, Hexium, expert runes |
| 5 | Theory notes, mystical relics, wizard and archmage wand gems, dark primal wand cores, enchanted Hexium gear, power 4 spell scrolls, crystals and clusters, Hexium ingots, the Power rune and Forbidden runes, and hints of the Hallowed |

Spell scrolls hold ready-to-cast damage spells, and anyone can cast a scroll, so they're never wasted.

**Research gating.** Much of Primal Magick is only useful once you've researched it: a Hexium ingot is a prize for a
player who knows Hexium and a paperweight for one who doesn't. So the loot checks the research of the player who
opens the chest, and swaps in something useful when they can't use the real find yet:

| Find | Needs | Otherwise |
|---|---|---|
| Blood, Infernal or Void essence | That source discovered | Earth, Sea, Sky, Sun or Moon essence |
| Primalite ingots | Primalite | Essence shards |
| Hexium nuggets and ingots | Hexium | Primalite ingots if you know Primalite, otherwise shards (a Hexium wand cap at tier 5) |
| Essence crystals | Crystal Synthesis | Theory notes, or theory notes and shards |
| Essence clusters | Cluster Synthesis | Crystals, or theory notes |
| A named rune (Earth, Project, Absorb, Power, ...) | That rune's own research | Unattuned runes if you know Basic Runeworking, otherwise shards |
| Hallowsteel ingot, Grace rune | Hallowsteel, the Grace rune | Hallowed essence shards and crystals |

Each rune needs its own research, so until you've learned a few, expect unattuned runes and essence more often than
named runes. A chest broken before anyone opens it has no player to check, so it rolls the substitutes.

**The Hallowed.** Tier 5 chests can hold hints of the Hallowed: hallowsteel and saintswool gear, hallowood logs,
Hallowed essence dust, Heavenly culture books and, rarely, a sacred shield. None of these reveals the Hallowed: dungeon
loot never contains a Hallowed Orb or a hallowood sapling. Once you've discovered the Hallowed yourself, the hints
can turn into Hallowed shards and crystals, and the ingot and rune from the table above.

**Themed extras.** Plague Asylum and Scorched Mines chests can hold Forbidden culture books. Plague Asylum treasure
can hold blood notes, Scorched Mines and Foundry treasure infernal notes, and Aviary treasure void notes.

Barrels and storage tables get nothing extra, so WDA's barrel rooms don't become loot piñatas. That includes Shiraz
Palace's gardens, whose table is used almost only by barrels.

#### Magical mobs
When a spawner, a trial spawner or the dungeon's own placement creates a mob, the mod marks it. At the end of that
tick it works out which dungeon the mob is in. Outside a tiered dungeon the mark is dropped and the mob is ordinary.
Inside one, the mob remembers its tier and, at tier 3-5, rolls affixes from the list below, limited by its tier and
what kind of mob it is. A mob riding another counts as one unit with its mount: only the one with the most possible
affixes rolls them. Items riding a mob (WDA likes to stack potions and fireworks on skeletons) don't count.

| Affix | Tiers | Mobs | Effect |
|---|---|---|---|
| Rending | 3-5 | Melee mobs holding a weapon | Rending II, III or IV on the weapon |
| Leeching | 3-5 | Melee mobs holding a weapon | Lifesteal II, III or IV on the weapon |
| Earthcaller, Tidecaller, Stormcaller | 3-4 | Casters | Earth, Sea or Sky spells |
| Bloodcaller | 4-5 | Casters | Blood spells, which ignore armour points |
| Voidcaller | 5 | Casters | Void spells, which ignore armour points |
| Sunfire | 4 | Casters in Scorched Mines, Foundry and Kisegi Sanctuary | Infernal spells, plus permanent fire resistance |
| Stormlord | 5 | Casters | Sky bolts, which can't be dodged (see below) |
| Warded | 4-5 | Mobs wearing armour | Magick Protection I or II on their armour |
| Enderlocked | 4-5 | Melee mobs | Half their hits inflict Enderlock for 5 seconds |
| Spellbreaker | 4-5 | Mini-bosses only | Half their hits inflict Mana Impedance for 10 seconds |

Melee mobs are zombies, husks, drowned, vindicators, piglins, piglin brutes, zombified piglins and wither skeletons.
Casters are skeletons, strays, wither skeletons, zombies, husks, pillagers, evokers, illusioners, witches and blazes.
A mob gets at most one weapon affix, one spell and one ward. WDA's named mini-bosses (the Foundry Guardian, the
Gearling and friends) get one extra roll, which is the only way to get Spellbreaker.

An affixed mob is named after its first affix, for example "Voidcaller Wither Skeleton". A mini-boss keeps its own
name with the affix in brackets. Mobs named "Dinnerbone" or "Grumm" (Shiraz Palace's upside-down skeletons) keep
their names untouched. Gear an affix enchants never drops.

**How spells work.** A caster casts at its target when it has line of sight, the target is in range, and its cooldown
is up. First it winds up for a moment, with particles in the spell's colour and an evoker's casting sound, and only
then fires. If it loses sight of you by the end of the wind-up, the spell fizzles and the cooldown still runs, so
breaking line of sight is the counterplay. Casting doesn't interrupt the mob's own attacks: a skeleton keeps shooting
and a zombie keeps chasing you while it winds up.

Spells are Primal Magick projectiles, which fly like arrows, so casters aim with an arc that allows for the drop.
They don't lead moving targets, so you can dodge by moving. A caster won't cast if the arc would hit a ceiling or a
lintel on the way. Stormlords cast Sky bolts instead, which hit instantly and can't be dodged, so they have less
range, a longer wind-up and a longer cooldown. Break line of sight while they wind up. Cobwebs, torches, lanterns and
chains stop bolts too.

| Spell | Damage (Normal) | Range | Wind-up | Cooldown |
|---|---|---|---|---|
| Tier 3 (Earth, Sea, Sky) | 7 | 20 blocks | 1 s | 5 s |
| Tier 4 (Earth, Sea, Sky, Sunfire) | 11 | 24 blocks | 0.75 s | 4 s |
| Tier 4 Blood | 9, ignores armour points | 24 blocks | 0.75 s | 4 s |
| Tier 5 Blood, Void | 13, ignores armour points | 28 blocks | 0.75 s | 3 s |
| Stormlord bolt | 12 | 16 blocks | 1.5 s | 6 s |

**Spell damage.** Spell damage to players doesn't come from Primal Magick's own formula, which halves spell damage
against players. Each spell does the damage in the table, scaled for difficulty like other mob damage (about half on
Easy, 1.5 times on Hard, so a tier 5 Voidcaller does 13 on Normal and 19.5 on Hard). Armour points still count except
where the table says otherwise, and Protection, Magick Protection and Primal Magick's wards all still apply, so Magick
Protection gear is what makes the armour-ignoring spells survivable. Dungeon spells don't hurt other mobs, so casters
can't wipe out their own dungeon. They do hurt your tamed pets and Primal Magick companions (golems and pixies), with
Primal Magick's normal spell damage. A spell that hits a mount nobody owns (a pig, a strider) does nothing, so the
mount shields its rider.

**Drops.** When a player kills them, tier 3-5 dungeon mobs can also drop relic fragments and essence, and at tier 4
and up Forbidden essence and crystals for players who have the research. A mob and its mount drop these once between
them. Spawner mobs count every time, so a spawner farm in a tier 3-5 dungeon keeps giving these drops.

Every affixed mob has a name, so the server log gets a vanilla "Named entity ... died" line each time one dies. A
spawner farm makes that noisy.

#### Exploration knowledge
Finding a dungeon for the first time teaches you something: 1 observation for tier 3, 2 observations for tier 4,
and a theory for tier 5. This rides on WDA's own "Find ..." advancements, which are earned once per player, so you
need First Steps done first. A dungeon found before that never pays out.

#### WDA fixes
- Six loot tables that WDA's chests and barrels name but WDA doesn't ship (three Desert City sizes, the small Illager
  Fortress, and a Mushroom House barrel and Mushroom Village weaponry chest) now have real loot, so those containers
  no longer generate empty.
- Seven WDA advancements are replaced with working copies. Five fail to load on 26.1 because they use an old icon
  format. Find Fishing Hut's parent advancement doesn't exist, and Find Mechanical Nest sits under the blimp
  advancement, which can't be earned now that blimps never generate, so those two move under WDA's root.
- The advancement fixes only need WDA, so they apply even with the dungeons feature turned off.

#### Dungeon settings
Per world, in the `[dungeons]` section of `serverconfig/primalmagickextended-server.toml` (also editable from the
Mods screen while playing a single-player or LAN-hosted world):

| Option | Default | Meaning |
|---|---|---|
| `radiusTier1` to `radiusTier5` | `0`, `1000`, `1000`, `2000`, `3000` | Minimum distance in blocks from the safe zone's centre to the start of a dungeon of that tier. |
| `centerOnWorldSpawn` | `true` | Measure overworld distances from the world spawn. `false` measures from (0,0). Other dimensions always use (0,0). |
| `mobMagic` | `true` | Mark dungeon mobs and give them affixes. |
| `spellDamageScale` | `1.0` | Multiplier for dungeon spell damage to players, applied before the difficulty scaling. |
| `explorationRewards` | `true` | Grant knowledge for finding tier 3-5 dungeons. |

- Radius and centre changes apply to newly generated chunks at once, but `/locate` and explorer maps only see them
  after a restart. The same goes for moving the world spawn with `/setworldspawn`.
- Turning `mobMagic` off stops new mobs from being marked, and at once stops the casting, on-hit effects and spell
  damage rules of mobs that already have affixes, a cast that's winding up included. Their names, enchanted gear and
  fire resistance stay. Turning it back on takes effect at once too.

**Data packs.** Dungeon tiers come from the structure tags `primalmagickextended:wda/tier_1` to `wda/tier_5`, so a
data pack can move a dungeon to another tier. That moves its safe-zone radius and the tier its mobs get (their
affixes and drops), but not its chest loot or its exploration reward, which follow the mod's built-in tier list.
Affixes are data too, in the `primalmagickextended:dungeon_affix` registry, so a data pack can add, change or remove
them.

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
- `dungeons`: the When Dungeons Arise integration (see Dungeons, which also has its per-world settings).

A disabled feature's Grimoire entries and recipes are not loaded: they do not appear in the Grimoire (not even as
upcoming research or on other entries' pages) or in the Arcane Workbench or crafting table recipe books, even for
players who had researched them, and the Find Familiar spell is no longer offered at the Spellcrafting Altar.
Changes take effect after restarting the game or server. Turning a feature off does not remove anything already in a
world: its blocks, items and creatures stay registered, keep working, and remain available from the creative menu
and `/give`. On a dedicated server, the server's setting applies to every player.
Turning off `generated_affinities` stops the generation; blocks that only had a generated affinity have none again.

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
