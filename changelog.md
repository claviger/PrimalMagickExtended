Unreleased
----------
* Now targets the official Primal Magick for Minecraft 26.1 (7.0.0-beta or later) instead of the private 26.1 port, and requires NeoForge 26.1.2.126 or later
* Recipes now carry the research tier that official Primal Magick requires, so the collar, catalyst and rune recipes load again
* Added When Dungeons Arise integration (dungeons feature): a tiered safe zone around world spawn (newly generated chunks only), no blimps, research-aware Primal Magick loot in dungeon chests, magical affixes and spells for dungeon mobs, and knowledge for finding tier 3-5 dungeons
* Fixed six When Dungeons Arise loot tables that were missing, so their chests and barrels no longer generate empty, and seven of its advancements that did not load or could never show on Minecraft 26.1 (these fixes apply whenever When Dungeons Arise is installed, even with the dungeons feature off)

v0.3.0
------
* Added Generated Affinities: natural blocks without a Primal Magick affinity (such as those of biome mods) get one worked out from what they are and where world generation puts them, regenerated at start-up and on /reload
* Slabs, buttons and other blocks crafted from generated-affinity blocks that Primal Magick's recipe scan rounds down to nothing get 1 of each source of their ingredients
* Each run writes a report of the generated affinities and their reasons, and the entries in data pack format, to primalmagickextended/ in the game directory
* Primal Magick's /pm affinities lint and generateDatapack still list items that only have a generated affinity, and /pm affinities explain reports generated affinities as such
* Generated affinities can be turned off with generated_affinities in the common config's [features] section

v0.2.0
------
* Added Portal Travel (Manaweaving, expert tier): craft Portal Catalysts at the Arcane Workbench and use one inside a closed frame of any single block to open a coloured portal
* Portals link to a compatible portal of the same colour and frame material within 100 blocks
* Added Enhancer, Strong Enhancer and Infinity Runes to extend portal range to 1,000 blocks, 10,000 blocks and unlimited
* Added Gate Runes to link portals across dimensions, and Haste Runes for instant travel
* Portal behaviour is configurable per world (range, dimensions, haste, private portals, redstone, frame filter) and sounds per client
* Portal mechanics are adapted from Custom Portals by Palyon (MIT)
* Features (familiars, portals) can each be disabled in the common config, removing their Grimoire entries and recipes

v0.1.0
------
* Initial release for Minecraft 26.1.2 on NeoForge, as an add-on to the Primal Magick 26.1 port
* Added the Familiar Collar, a ritual that lets you bind a tamed pet as your familiar
* Added the Find Familiar spell payload, to summon and dismiss your familiar
* Added /primalmagickextended familiar summon|dismiss|clear (alias /pmx) for administrators
* Familiars cannot be harmed and grant a mana discount of about five percent while nearby
