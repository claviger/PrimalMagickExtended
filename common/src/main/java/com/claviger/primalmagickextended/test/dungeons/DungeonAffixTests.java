package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffix;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffixes;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffixesPMX;
import com.claviger.primalmagickextended.common.dungeons.affixes.TierRange;
import com.claviger.primalmagickextended.common.registries.RegistryKeysPMX;
import com.claviger.primalmagickextended.common.tags.EntityTypeTagsPMX;
import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.verdantartifice.primalmagick.common.sources.Sources;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Tests the dungeon affix registry and affix selection.
 */
public class DungeonAffixTests extends AbstractBaseTest {
    public static void dungeon_affixes_load_and_resolve(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var registry = access.lookupOrThrow(RegistryKeysPMX.DUNGEON_AFFIXES);
        assertValueEqual(helper, DungeonAffixesPMX.KEYS.size(), registry.size(), "every shipped affix loads");
        var enchantments = access.lookupOrThrow(Registries.ENCHANTMENT);
        var effects = access.lookupOrThrow(Registries.MOB_EFFECT);
        registry.listElements().forEach(ref -> {
            DungeonAffix affix = ref.value();
            String name = ref.key().identifier().toString();
            affix.weaponEnchantments().keySet().forEach(key -> assertTrue(helper, enchantments.containsKey(key), name + " enchantment " + key));
            affix.armorEnchantments().keySet().forEach(key -> assertTrue(helper, enchantments.containsKey(key), name + " enchantment " + key));
            affix.effects().forEach(effect -> assertTrue(helper, effects.containsKey(effect.id()), name + " effect " + effect.id()));
            affix.onHitEffects().forEach(effect -> assertTrue(helper, effects.containsKey(effect.id()), name + " effect " + effect.id()));
            affix.spell().ifPresent(spell -> {
                assertTrue(helper, Sources.get(spell.source()) != null, name + " source " + spell.source());
                assertTrue(helper, spell.playerDamage() > 0F, name + " player damage");
            });
            assertTrue(helper, affix.weight() > 0, name + " weight");
        });
        // Every named WDA mob is in a tier 3 or 4 dungeon, so the boss affix must reach tier 4
        DungeonAffix spellbreaker = registry.getValueOrThrow(DungeonAffixesPMX.SPELLBREAKER);
        assertTrue(helper, spellbreaker.isBossOnly(), "spellbreaker is boss-only");
        assertTrue(helper, spellbreaker.tiers().contains(4) && spellbreaker.tiers().contains(5), "spellbreaker spans tiers 4-5");
        helper.succeed();
    }

    public static void affix_rolls_respect_budget_and_groups(GameTestHelper helper) {
        var melee = candidate("melee", 10, Optional.of("weapon"));
        var melee2 = candidate("melee2", 10, Optional.of("weapon"));
        var ward = candidate("ward", 10, Optional.of("ward"));
        var free = candidate("free", 10, Optional.empty());
        var boss = candidate("boss", 10, Optional.of(DungeonAffix.BOSS_GROUP));
        List<DungeonAffixes.Candidate> all = List.of(melee, melee2, ward, free, boss);
        RandomSource random = RandomSource.create(42L);

        int tier3Hits = 0;
        boolean bossSeen = false;
        for (int i = 0; i < 1000; i++) {
            var tier5 = DungeonAffixes.roll(all, 5, false, random);
            assertValueEqual(helper, 2, tier5.size(), "tier 5 budget");
            assertFalse(helper, tier5.contains(boss), "boss affix outside the boss roll");
            assertFalse(helper, tier5.contains(melee) && tier5.contains(melee2), "two affixes from one group");

            var named = DungeonAffixes.roll(all, 5, true, random);
            assertTrue(helper, named.size() <= 3, "named budget");
            bossSeen |= named.contains(boss);

            assertTrue(helper, DungeonAffixes.roll(all, 2, true, random).isEmpty(), "tier 2 gets nothing");
            tier3Hits += DungeonAffixes.roll(all, 3, false, random).size();
        }
        assertTrue(helper, bossSeen, "named mobs can roll the boss group");
        assertTrue(helper, tier3Hits > 300 && tier3Hits < 500, "tier 3 rolls one affix about 40% of the time, got " + tier3Hits);
        helper.succeed();
    }

    public static void bolt_affix_limits_are_enforced(GameTestHelper helper) {
        assertTrue(helper, decodeBolt("[5, 5]", 16, false, "sky").isSuccess(), "a valid bolt affix decodes");
        assertTrue(helper, decodeBolt("[4, 5]", 16, false, "sky").isError(), "bolt below tier 5");
        assertTrue(helper, decodeBolt("[5, 5]", 24, false, "sky").isError(), "bolt range over 16");
        assertTrue(helper, decodeBolt("[5, 5]", 16, true, "sky").isError(), "armor piercing bolt");
        assertTrue(helper, decodeBolt("[5, 5]", 16, false, "blood").isError(), "blood bolt");
        helper.succeed();
    }

    private static DataResult<DungeonAffix> decodeBolt(String tiers, int range, boolean pierce, String source) {
        String json = "{\"entities\": \"#primalmagickextended:dungeon_casters\", \"tiers\": " + tiers + ", \"weight\": 6, "
                + "\"spell\": {\"source\": \"primalmagick:" + source + "\", \"vehicle\": \"bolt\", \"power\": 4, \"player_damage\": 12.0, "
                + "\"pierce_armor\": " + pierce + ", \"range\": " + range + "}}";
        return DungeonAffix.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json));
    }

    private static DungeonAffixes.Candidate candidate(String name, int weight, Optional<String> group) {
        DungeonAffix affix = new DungeonAffix(EntityTypeTagsPMX.DUNGEON_AFFIXABLE, Optional.empty(), new TierRange(3, 5), weight, group,
                Map.of(), Map.of(), List.of(), List.of(), Optional.empty(), "");
        return new DungeonAffixes.Candidate(ResourceUtilsPMX.loc(name), affix);
    }
}
