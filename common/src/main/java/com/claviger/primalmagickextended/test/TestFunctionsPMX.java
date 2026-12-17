package com.claviger.primalmagickextended.test;

import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.claviger.primalmagickextended.test.affinities.GeneratedAffinityTests;
import com.claviger.primalmagickextended.test.dungeons.CastDungeonSpellGoalTests;
import com.claviger.primalmagickextended.test.dungeons.DungeonAffixTests;
import com.claviger.primalmagickextended.test.dungeons.DungeonConfigTests;
import com.claviger.primalmagickextended.test.dungeons.DungeonDamageTests;
import com.claviger.primalmagickextended.test.dungeons.DungeonLootTests;
import com.claviger.primalmagickextended.test.dungeons.DungeonMobAttachmentTests;
import com.claviger.primalmagickextended.test.dungeons.DungeonMobTests;
import com.claviger.primalmagickextended.test.dungeons.LootConditionTests;
import com.claviger.primalmagickextended.test.dungeons.PlacementFilterTests;
import com.claviger.primalmagickextended.test.dungeons.PlacementMixinTests;
import com.claviger.primalmagickextended.test.dungeons.WdaLootTableListTests;
import com.claviger.primalmagickextended.test.dungeons.WdaStructureTests;
import com.claviger.primalmagickextended.test.familiars.FamiliarCollarTests;
import com.claviger.primalmagickextended.test.familiars.FamiliarCommandTests;
import com.claviger.primalmagickextended.test.familiars.FamiliarDataTests;
import com.claviger.primalmagickextended.test.familiars.FamiliarManaEfficiencyTests;
import com.claviger.primalmagickextended.test.familiars.FamiliarManagerTests;
import com.claviger.primalmagickextended.test.familiars.FamiliarPolymorphTests;
import com.claviger.primalmagickextended.test.familiars.FamiliarProtectionTests;
import com.claviger.primalmagickextended.test.familiars.FamiliarResearchTests;
import com.claviger.primalmagickextended.test.familiars.FindFamiliarPayloadTests;
import com.claviger.primalmagickextended.test.features.FeatureToggleTests;
import com.claviger.primalmagickextended.test.portals.PortalCodecTests;
import com.claviger.primalmagickextended.test.portals.PortalConfigTests;
import com.claviger.primalmagickextended.test.portals.PortalFixTests;
import com.claviger.primalmagickextended.test.portals.PortalLinkTests;
import com.claviger.primalmagickextended.test.portals.PortalPersistenceTests;
import com.claviger.primalmagickextended.test.portals.PortalRegistrationTests;
import com.claviger.primalmagickextended.test.portals.PortalResearchTests;
import com.claviger.primalmagickextended.test.portals.PortalTravelTests;
import com.claviger.primalmagickextended.test.portals.PortalWorldTests;
import com.verdantartifice.primalmagick.common.registries.IRegistryItem;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.function.Consumer;

/**
 * Registrations of every game test function in the mod. Each function is paired with a test
 * instance in {@link TestInstancesPMX}.
 */
public class TestFunctionsPMX {
    public static void init() {
        // Pass the service initialization through this class so it gets class loaded and fields registered
        ServicesPMX.TEST_FUNCTIONS_REGISTRY.init();
    }

    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CANARY = register("canary", CanaryTest::canary);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_COLLAR_ITEM_IS_REGISTERED = register("familiar_collar_item_is_registered", FamiliarCollarTests::familiar_collar_item_is_registered);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RESEARCH_ENTRIES_ARE_REGISTERED_WITH_EXPECTED_PARENTS = register("research_entries_are_registered_with_expected_parents", FamiliarResearchTests::research_entries_are_registered_with_expected_parents);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RITUAL_RECIPE_HAS_EXPECTED_INGREDIENTS_AND_REQUIREMENT = register("ritual_recipe_has_expected_ingredients_and_requirement", FamiliarResearchTests::ritual_recipe_has_expected_ingredients_and_requirement);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RITUAL_RECIPE_REQUIREMENT_UNMET_WITHOUT_RESEARCH = register("ritual_recipe_requirement_unmet_without_research", FamiliarResearchTests::ritual_recipe_requirement_unmet_without_research);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RITUAL_ALTAR_FINISH_CRAFT_YIELDS_FAMILIAR_COLLAR = register("ritual_altar_finish_craft_yields_familiar_collar", FamiliarResearchTests::ritual_altar_finish_craft_yields_familiar_collar);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_COLLAR_AFFINITY_HAS_EXPECTED_SOURCES = register("familiar_collar_affinity_has_expected_sources", FamiliarResearchTests::familiar_collar_affinity_has_expected_sources);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLAYER_FAMILIAR_ROUND_TRIPS_THROUGH_CODEC = register("player_familiar_round_trips_through_codec", FamiliarDataTests::player_familiar_round_trips_through_codec);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLAYER_FAMILIAR_ATTACHMENT_IS_AVAILABLE_AND_EMPTY_BY_DEFAULT = register("player_familiar_attachment_is_available_and_empty_by_default", FamiliarDataTests::player_familiar_attachment_is_available_and_empty_by_default);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ENTITY_BINDING_CAN_BE_SET_READ_AND_CLEARED = register("entity_binding_can_be_set_read_and_cleared", FamiliarDataTests::entity_binding_can_be_set_read_and_cleared);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ENTITY_BINDING_SURVIVES_ENTITY_SAVE_AND_LOAD = register("entity_binding_survives_entity_save_and_load", FamiliarDataTests::entity_binding_survives_entity_save_and_load);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BIND_MARKS_PET_AND_STORES_SNAPSHOT = register("bind_marks_pet_and_stores_snapshot", FamiliarManagerTests::bind_marks_pet_and_stores_snapshot);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BIND_DOES_NOT_CONSUME_COLLAR_IN_CREATIVE = register("bind_does_not_consume_collar_in_creative", FamiliarManagerTests::bind_does_not_consume_collar_in_creative);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DISMISS_REMOVES_ENTITY_AND_UPDATES_SNAPSHOT = register("dismiss_removes_entity_and_updates_snapshot", FamiliarManagerTests::dismiss_removes_entity_and_updates_snapshot);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SUMMON_RESTORES_FAMILIAR_BESIDE_PLAYER_WITH_NAME_AND_NEW_IDENTITY = register("summon_restores_familiar_beside_player_with_name_and_new_identity", FamiliarManagerTests::summon_restores_familiar_beside_player_with_name_and_new_identity);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TOGGLE_DISMISSES_WHEN_IN_PLAY_AND_SUMMONS_WHEN_ABSENT = register("toggle_dismisses_when_in_play_and_summons_when_absent", FamiliarManagerTests::toggle_dismisses_when_in_play_and_summons_when_absent);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TOGGLE_TWICE_IN_ONE_TICK_TOGGLES_ONCE = register("toggle_twice_in_one_tick_toggles_once", FamiliarManagerTests::toggle_twice_in_one_tick_toggles_once);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TOGGLE_WITHIN_DEBOUNCE_WINDOW_IS_IGNORED = register("toggle_within_debounce_window_is_ignored", FamiliarManagerTests::toggle_within_debounce_window_is_ignored);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SUMMON_WITH_NO_FAMILIAR_SENDS_MESSAGE = register("summon_with_no_familiar_sends_message", FamiliarManagerTests::summon_with_no_familiar_sends_message);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DISMISS_EJECTS_RIDING_OWNER = register("dismiss_ejects_riding_owner", FamiliarManagerTests::dismiss_ejects_riding_owner);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BIND_SNAPSHOT_STRIPS_PASSENGERS = register("bind_snapshot_strips_passengers", FamiliarManagerTests::bind_snapshot_strips_passengers);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SUMMON_WHEN_IN_PLAY_DOES_NOT_DUPLICATE = register("summon_when_in_play_does_not_duplicate", FamiliarManagerTests::summon_when_in_play_does_not_duplicate);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SUMMON_CLEARS_HARMFUL_EFFECTS = register("summon_clears_harmful_effects", FamiliarManagerTests::summon_clears_harmful_effects);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DISMISS_STORES_LIVE_ENTITY_TYPE = register("dismiss_stores_live_entity_type", FamiliarManagerTests::dismiss_stores_live_entity_type);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_BINDS_OWN_TAMED_WOLF = register("collar_binds_own_tamed_wolf", FamiliarCollarTests::collar_binds_own_tamed_wolf);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_BINDS_OWN_TAMED_HORSE = register("collar_binds_own_tamed_horse", FamiliarCollarTests::collar_binds_own_tamed_horse);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_BINDS_TRUSTING_FOX = register("collar_binds_trusting_fox", FamiliarCollarTests::collar_binds_trusting_fox);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_IGNORES_UNTRUSTING_FOX = register("collar_ignores_untrusting_fox", FamiliarCollarTests::collar_ignores_untrusting_fox);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_IGNORES_UNTAMED_WOLF = register("collar_ignores_untamed_wolf", FamiliarCollarTests::collar_ignores_untamed_wolf);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_IGNORES_WOLF_OWNED_BY_ANOTHER_PLAYER = register("collar_ignores_wolf_owned_by_another_player", FamiliarCollarTests::collar_ignores_wolf_owned_by_another_player);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_IGNORES_NON_CANDIDATE_ANIMAL = register("collar_ignores_non_candidate_animal", FamiliarCollarTests::collar_ignores_non_candidate_animal);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_ON_OWN_FAMILIAR_DOES_NOTHING = register("collar_on_own_familiar_does_nothing", FamiliarCollarTests::collar_on_own_familiar_does_nothing);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_ON_ANOTHER_PLAYERS_FAMILIAR_DOES_NOTHING = register("collar_on_another_players_familiar_does_nothing", FamiliarCollarTests::collar_on_another_players_familiar_does_nothing);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_CONVERTS_OCELOT_INTO_OCELOT_CAT_FAMILIAR = register("collar_converts_ocelot_into_ocelot_cat_familiar", FamiliarCollarTests::collar_converts_ocelot_into_ocelot_cat_familiar);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> OCELOT_CAT_VARIANT_IS_REGISTERED = register("ocelot_cat_variant_is_registered", FamiliarCollarTests::ocelot_cat_variant_is_registered);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_NAMES_UNNAMED_OCELOT_CAT_OCELOT = register("collar_names_unnamed_ocelot_cat_ocelot", FamiliarCollarTests::collar_names_unnamed_ocelot_cat_ocelot);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_KEEPS_NAME_TAG_NAME_WHEN_CONVERTING_OCELOT = register("collar_keeps_name_tag_name_when_converting_ocelot", FamiliarCollarTests::collar_keeps_name_tag_name_when_converting_ocelot);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COLLAR_CONVERTS_LEASHED_OCELOT_KEEPING_LEASH = register("collar_converts_leashed_ocelot_keeping_leash", FamiliarCollarTests::collar_converts_leashed_ocelot_keeping_leash);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CLIENT_SIDE_COLLAR_USE_IS_PREDICTED_FOR_OWNED_PET = register("client_side_collar_use_is_predicted_for_owned_pet", FamiliarCollarTests::client_side_collar_use_is_predicted_for_owned_pet);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_DISMISSES_INSTEAD_OF_TAKING_DAMAGE = register("familiar_dismisses_instead_of_taking_damage", FamiliarProtectionTests::familiar_dismisses_instead_of_taking_damage);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_DISMISSES_ON_GENERIC_KILL = register("familiar_dismisses_on_generic_kill", FamiliarProtectionTests::familiar_dismisses_on_generic_kill);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_DISMISSES_ON_FIRE_DAMAGE = register("familiar_dismisses_on_fire_damage", FamiliarProtectionTests::familiar_dismisses_on_fire_damage);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BINDING_NEW_FAMILIAR_RELEASES_OLD_ONE_UNHARMED = register("binding_new_familiar_releases_old_one_unharmed", FamiliarProtectionTests::binding_new_familiar_releases_old_one_unharmed);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BINDING_NEW_FAMILIAR_SUMMONS_DISMISSED_OLD_ONE_FIRST = register("binding_new_familiar_summons_dismissed_old_one_first", FamiliarProtectionTests::binding_new_familiar_summons_dismissed_old_one_first);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STALE_GENERATION_FAMILIAR_IS_REMOVED_ON_JOIN = register("stale_generation_familiar_is_removed_on_join", FamiliarProtectionTests::stale_generation_familiar_is_removed_on_join);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CURRENT_GENERATION_FAMILIAR_IS_ADOPTED_ON_JOIN = register("current_generation_familiar_is_adopted_on_join", FamiliarProtectionTests::current_generation_familiar_is_adopted_on_join);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUPLICATE_FAMILIAR_IS_REMOVED_ON_JOIN = register("duplicate_familiar_is_removed_on_join", FamiliarProtectionTests::duplicate_familiar_is_removed_on_join);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_WITH_OFFLINE_OWNER_IS_REMOVED_ON_JOIN = register("familiar_with_offline_owner_is_removed_on_join", FamiliarProtectionTests::familiar_with_offline_owner_is_removed_on_join);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> LOGOUT_DISMISSES_FAMILIAR_IN_PLAY = register("logout_dismisses_familiar_in_play", FamiliarProtectionTests::logout_dismisses_familiar_in_play);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CHUNK_UNLOAD_STORES_FAMILIAR_AND_ROTATES_GENERATION = register("chunk_unload_stores_familiar_and_rotates_generation", FamiliarProtectionTests::chunk_unload_stores_familiar_and_rotates_generation);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CHUNK_HIDDEN_LEAVE_STORES_FAMILIAR_WITHOUT_REMOVING_IT = register("chunk_hidden_leave_stores_familiar_without_removing_it", FamiliarProtectionTests::chunk_hidden_leave_stores_familiar_without_removing_it);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> LEAVE_LEVEL_IGNORES_DISCARDED_FAMILIAR = register("leave_level_ignores_discarded_familiar", FamiliarProtectionTests::leave_level_ignores_discarded_familiar);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STALE_GENERATION_FAMILIAR_IS_REJECTED_BY_REAL_JOIN_EVENT = register("stale_generation_familiar_is_rejected_by_real_join_event", FamiliarProtectionTests::stale_generation_familiar_is_rejected_by_real_join_event);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STALE_BOUND_MOB_IS_DISCARDED_BY_PERIODIC_CHECK = register("stale_bound_mob_is_discarded_by_periodic_check", FamiliarProtectionTests::stale_bound_mob_is_discarded_by_periodic_check);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DEATH_SAFETY_NET_DISMISSES_FAMILIAR = register("death_safety_net_dismisses_familiar", FamiliarProtectionTests::death_safety_net_dismisses_familiar);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ZERO_DAMAGE_HIT_DOES_NOT_DISMISS = register("zero_damage_hit_does_not_dismiss", FamiliarProtectionTests::zero_damage_hit_does_not_dismiss);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STALE_FAMILIAR_IN_BOAT_IS_SWEPT = register("stale_familiar_in_boat_is_swept", FamiliarProtectionTests::stale_familiar_in_boat_is_swept);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_PAYLOAD_IS_REGISTERED = register("find_familiar_payload_is_registered", FindFamiliarPayloadTests::find_familiar_payload_is_registered);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_PAYLOAD_TOGGLES_FOR_CASTER = register("find_familiar_payload_toggles_for_caster", FindFamiliarPayloadTests::find_familiar_payload_toggles_for_caster);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_PAYLOAD_IGNORES_BURST_POINTS = register("find_familiar_payload_ignores_burst_points", FindFamiliarPayloadTests::find_familiar_payload_ignores_burst_points);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_PAYLOAD_WITH_NO_FAMILIAR_DOES_NOTHING = register("find_familiar_payload_with_no_familiar_does_nothing", FindFamiliarPayloadTests::find_familiar_payload_with_no_familiar_does_nothing);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_PAYLOAD_HIDDEN_WITHOUT_RESEARCH_AND_SHOWN_WITH_IT = register("find_familiar_payload_hidden_without_research_and_shown_with_it", FindFamiliarPayloadTests::find_familiar_payload_hidden_without_research_and_shown_with_it);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_WAND_CAST_DEDUCTS_MANA_AND_DISMISSES = register("find_familiar_wand_cast_deducts_mana_and_dismisses", FindFamiliarPayloadTests::find_familiar_wand_cast_deducts_mana_and_dismisses);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_MINE_DOES_NOT_TOGGLE = register("find_familiar_mine_does_not_toggle", FindFamiliarPayloadTests::find_familiar_mine_does_not_toggle);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_SPELL_PACKAGE_ROUND_TRIPS_THROUGH_CODECS = register("find_familiar_spell_package_round_trips_through_codecs", FindFamiliarPayloadTests::find_familiar_spell_package_round_trips_through_codecs);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_NEARBY_ADDS_FIVE_TO_WAND_COST_MODIFIER = register("familiar_nearby_adds_five_to_wand_cost_modifier", FamiliarManaEfficiencyTests::familiar_nearby_adds_five_to_wand_cost_modifier);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_FAR_AWAY_ADDS_NOTHING = register("familiar_far_away_adds_nothing", FamiliarManaEfficiencyTests::familiar_far_away_adds_nothing);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DISMISSED_FAMILIAR_ADDS_NOTHING = register("dismissed_familiar_adds_nothing", FamiliarManaEfficiencyTests::dismissed_familiar_adds_nothing);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FAMILIAR_BONUS_REDUCES_SPELL_MANA_CONSUMED = register("familiar_bonus_reduces_spell_mana_consumed", FamiliarManaEfficiencyTests::familiar_bonus_reduces_spell_mana_consumed);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> POLYMORPH_SWAP_BACK_KEEPS_CURRENT_BINDING = register("polymorph_swap_back_keeps_current_binding", FamiliarPolymorphTests::polymorph_swap_back_keeps_current_binding);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RELEASE_REWRITES_QUEUED_SWAPPER_BINDING = register("release_rewrites_queued_swapper_binding", FamiliarPolymorphTests::release_rewrites_queued_swapper_binding);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RELEASE_WITH_UNRESTORABLE_SNAPSHOT_CLEARS_FAMILIAR_AND_ALLOWS_BIND = register("release_with_unrestorable_snapshot_clears_familiar_and_allows_bind", FamiliarProtectionTests::release_with_unrestorable_snapshot_clears_familiar_and_allows_bind);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RELEASE_WITH_REFUSED_JOIN_ABORTS_BIND_AND_KEEPS_FAMILIAR = register("release_with_refused_join_aborts_bind_and_keeps_familiar", FamiliarProtectionTests::release_with_refused_join_aborts_bind_and_keeps_familiar);

    /**
     * Registers a game test function under the given name in this mod's namespace. Keep argument evaluation
     * inside the lambda body (e.g. {@code helper -> Tests.foo(helper, Sources.EARTH)}); never resolve registry
     * values when the function is registered, because this runs during mod construction.
     */
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SUMMON_COMMAND_SUMMONS_DISMISSED_FAMILIAR = register("summon_command_summons_dismissed_familiar", FamiliarCommandTests::summon_command_summons_dismissed_familiar);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SUMMON_COMMAND_REFUSES_WHEN_FAMILIAR_IS_ALREADY_IN_PLAY = register("summon_command_refuses_when_familiar_is_already_in_play", FamiliarCommandTests::summon_command_refuses_when_familiar_is_already_in_play);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DISMISS_COMMAND_DISMISSES_FAMILIAR_IN_PLAY = register("dismiss_command_dismisses_familiar_in_play", FamiliarCommandTests::dismiss_command_dismisses_familiar_in_play);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CLEAR_COMMAND_REVERTS_FAMILIAR_IN_PLAY_TO_ORDINARY_PET = register("clear_command_reverts_familiar_in_play_to_ordinary_pet", FamiliarCommandTests::clear_command_reverts_familiar_in_play_to_ordinary_pet);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CLEAR_COMMAND_RESTORES_DISMISSED_FAMILIAR_AS_ORDINARY_PET = register("clear_command_restores_dismissed_familiar_as_ordinary_pet", FamiliarCommandTests::clear_command_restores_dismissed_familiar_as_ordinary_pet);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COMMANDS_FAIL_WHEN_THERE_IS_NO_FAMILIAR = register("commands_fail_when_there_is_no_familiar", FamiliarCommandTests::commands_fail_when_there_is_no_familiar);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COMMANDS_REQUIRE_GAME_MASTER_PERMISSION_AND_ACCEPT_TARGETS_AND_ALIAS = register("commands_require_game_master_permission_and_accept_targets_and_alias", FamiliarCommandTests::commands_require_game_master_permission_and_accept_targets_and_alias);

    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CONFIG_SERVICE_REPORTS_PORTAL_DEFAULTS = register("config_service_reports_portal_defaults", PortalConfigTests::config_service_reports_portal_defaults);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SAME_COLOUR_AND_FRAME_WITHIN_DEFAULT_RANGE_LINK = register("same_colour_and_frame_within_default_range_link", PortalLinkTests::same_colour_and_frame_within_default_range_link);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BEYOND_DEFAULT_RANGE_DOES_NOT_LINK = register("beyond_default_range_does_not_link", PortalLinkTests::beyond_default_range_does_not_link);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WEAK_ENHANCER_EXTENDS_RANGE_TO_ONE_THOUSAND = register("weak_enhancer_extends_range_to_one_thousand", PortalLinkTests::weak_enhancer_extends_range_to_one_thousand);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STRONG_ENHANCER_EXTENDS_RANGE_TO_TEN_THOUSAND = register("strong_enhancer_extends_range_to_ten_thousand", PortalLinkTests::strong_enhancer_extends_range_to_ten_thousand);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> INFINITY_RUNE_HAS_UNLIMITED_RANGE = register("infinity_rune_has_unlimited_range", PortalLinkTests::infinity_rune_has_unlimited_range);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DIFFERENT_COLOUR_DOES_NOT_LINK = register("different_colour_does_not_link", PortalLinkTests::different_colour_does_not_link);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DIFFERENT_FRAME_DOES_NOT_LINK = register("different_frame_does_not_link", PortalLinkTests::different_frame_does_not_link);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CROSS_DIMENSION_NEEDS_GATE_RUNE = register("cross_dimension_needs_gate_rune", PortalLinkTests::cross_dimension_needs_gate_rune);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> NETHER_COORDINATES_SCALE_BY_EIGHT = register("nether_coordinates_scale_by_eight", PortalLinkTests::nether_coordinates_scale_by_eight);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PORTAL_LINKED_ELSEWHERE_IS_NOT_STOLEN = register("portal_linked_elsewhere_is_not_stolen", PortalLinkTests::portal_linked_elsewhere_is_not_stolen);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> HASTE_RUNE_SETS_ONE_TICK_DELAY = register("haste_rune_sets_one_tick_delay", PortalLinkTests::haste_rune_sets_one_tick_delay);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> REGISTRY_UNREGISTER_RELINKS_PARTNER = register("registry_unregister_relinks_partner", PortalLinkTests::registry_unregister_relinks_partner);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CUSTOM_PORTAL_ROUND_TRIPS_THROUGH_CODEC = register("custom_portal_round_trips_through_codec", PortalCodecTests::custom_portal_round_trips_through_codec);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CUSTOM_PORTAL_ROUND_TRIPS_THROUGH_STREAM_CODEC = register("custom_portal_round_trips_through_stream_codec", PortalCodecTests::custom_portal_round_trips_through_stream_codec);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STREAM_DECODING_REJECTS_IMPOSSIBLE_COUNTS = register("stream_decoding_rejects_impossible_counts", PortalCodecTests::stream_decoding_rejects_impossible_counts);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SAVED_DATA_RELINKS_PORTALS_ON_LOAD = register("saved_data_relinks_portals_on_load", PortalPersistenceTests::saved_data_relinks_portals_on_load);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SYNC_PACKET_ROUND_TRIPS_PORTALS = register("sync_packet_round_trips_portals", PortalPersistenceTests::sync_packet_round_trips_portals);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PORTAL_DATA_RESOLVES_SERVER_REGISTRY = register("portal_data_resolves_server_registry", PortalPersistenceTests::portal_data_resolves_server_registry);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PORTAL_BLOCKS_AND_ITEMS_ARE_REGISTERED = register("portal_blocks_and_items_are_registered", PortalRegistrationTests::portal_blocks_and_items_are_registered);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RUNE_BLOCKS_AND_ITEMS_ARE_REGISTERED = register("rune_blocks_and_items_are_registered", PortalRegistrationTests::rune_blocks_and_items_are_registered);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PORTAL_BLOCK_ENTITY_AND_PARTICLES_ARE_REGISTERED = register("portal_block_entity_and_particles_are_registered", PortalRegistrationTests::portal_block_entity_and_particles_are_registered);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CATALYST_BUILDS_PORTAL_IN_CLOSED_FRAME = register("catalyst_builds_portal_in_closed_frame", PortalWorldTests::catalyst_builds_portal_in_closed_frame);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CATALYST_FAILS_ON_MIXED_FRAME = register("catalyst_fails_on_mixed_frame", PortalWorldTests::catalyst_fails_on_mixed_frame);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CATALYST_FAILS_ON_OPEN_FRAME = register("catalyst_fails_on_open_frame", PortalWorldTests::catalyst_fails_on_open_frame);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TWO_MATCHING_PORTALS_LINK_AND_LIGHT = register("two_matching_portals_link_and_light", PortalWorldTests::two_matching_portals_link_and_light);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PORTALS_OF_DIFFERENT_COLOURS_DO_NOT_LINK = register("portals_of_different_colours_do_not_link", PortalWorldTests::portals_of_different_colours_do_not_link);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PORTALS_OF_DIFFERENT_FRAMES_DO_NOT_LINK = register("portals_of_different_frames_do_not_link", PortalWorldTests::portals_of_different_frames_do_not_link);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BREAKING_FRAME_COLLAPSES_PORTAL_AND_DROPS_CATALYST = register("breaking_frame_collapses_portal_and_drops_catalyst", PortalWorldTests::breaking_frame_collapses_portal_and_drops_catalyst);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLACING_AND_BREAKING_RUNE_UPDATES_PORTAL = register("placing_and_breaking_rune_updates_portal", PortalWorldTests::placing_and_breaking_rune_updates_portal);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SNEAK_USE_SETS_ARRIVAL_POINT = register("sneak_use_sets_arrival_point", PortalWorldTests::sneak_use_sets_arrival_point);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ENTITY_TELEPORTS_THROUGH_LINKED_PORTAL = register("entity_teleports_through_linked_portal", PortalTravelTests::entity_teleports_through_linked_portal);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RUNE_REMOVED_WITHOUT_PLAYER_UPDATES_COUNT = register("rune_removed_without_player_updates_count", PortalFixTests::rune_removed_without_player_updates_count);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RUNE_SET_BY_COMMAND_IS_COUNTED = register("rune_set_by_command_is_counted", PortalFixTests::rune_set_by_command_is_counted);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RUNE_RECOUNT_RELINKS_PORTAL = register("rune_recount_relinks_portal", PortalFixTests::rune_recount_relinks_portal);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> POWERED_PORTAL_STAYS_DARK_AFTER_RELOAD = register("powered_portal_stays_dark_after_reload", PortalFixTests::powered_portal_stays_dark_after_reload);

    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PORTAL_RESEARCH_ENTRIES_HAVE_EXPECTED_STRUCTURE = register("portal_research_entries_have_expected_structure", PortalResearchTests::portal_research_entries_have_expected_structure);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PORTAL_TRAVEL_IS_OPAQUE = register("portal_travel_is_opaque", PortalResearchTests::portal_travel_is_opaque);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CATALYST_RECIPES_ARE_ARCANE_AND_GATED = register("catalyst_recipes_are_arcane_and_gated", PortalResearchTests::catalyst_recipes_are_arcane_and_gated);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RUNE_RECIPES_ARE_ARCANE_AND_GATED = register("rune_recipes_are_arcane_and_gated", PortalResearchTests::rune_recipes_are_arcane_and_gated);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RECOLOUR_RECIPES_EXIST_FOR_EVERY_COLOUR = register("recolour_recipes_exist_for_every_colour", PortalResearchTests::recolour_recipes_exist_for_every_colour);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> NO_VANILLA_RECIPE_CRAFTS_PORTAL_ITEMS_EXCEPT_RECOLOURING = register("no_vanilla_recipe_crafts_portal_items_except_recolouring", PortalResearchTests::no_vanilla_recipe_crafts_portal_items_except_recolouring);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> RUNE_BLOCK_LOOT_DROPS_RUNE = register("rune_block_loot_drops_rune", PortalResearchTests::rune_block_loot_drops_rune);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FEATURES_ARE_ENABLED_BY_DEFAULT = register("features_are_enabled_by_default", FeatureToggleTests::features_are_enabled_by_default);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> EVERY_FEATURE_RESEARCH_ENTRY_AND_RECIPE_IS_CONDITIONED = register("every_feature_research_entry_and_recipe_is_conditioned", FeatureToggleTests::every_feature_research_entry_and_recipe_is_conditioned);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> OPAQUE_TAG_REFERENCE_IS_OPTIONAL = register("opaque_tag_reference_is_optional", FeatureToggleTests::opaque_tag_reference_is_optional);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STALE_RESEARCH_AND_RECIPE_KEYS_ARE_HARMLESS = register("stale_research_and_recipe_keys_are_harmless", FeatureToggleTests::stale_research_and_recipe_keys_are_harmless);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STALE_GRIMOIRE_TOPICS_ARE_CLEARED = register("stale_grimoire_topics_are_cleared", FeatureToggleTests::stale_grimoire_topics_are_cleared);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> FIND_FAMILIAR_PAYLOAD_NEEDS_ITS_ENTRY_LOADED = register("find_familiar_payload_needs_its_entry_loaded", FeatureToggleTests::find_familiar_payload_needs_its_entry_loaded);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> GENERATED_AFFINITIES_ARE_REGISTERED_AND_YIELD_TO_DATA = register("generated_affinities_are_registered_and_yield_to_data", GeneratedAffinityTests::generated_affinities_are_registered_and_yield_to_data);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ROUNDED_DOWN_CRAFTS_OF_GENERATED_ITEMS_GET_ONE_OF_EACH_SOURCE = register("rounded_down_crafts_of_generated_items_get_one_of_each_source", GeneratedAffinityTests::rounded_down_crafts_of_generated_items_get_one_of_each_source);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> LINT_STILL_LISTS_ITEMS_WITH_ONLY_A_GENERATED_AFFINITY = register("lint_still_lists_items_with_only_a_generated_affinity", GeneratedAffinityTests::lint_still_lists_items_with_only_a_generated_affinity);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CONFIG_SERVICE_REPORTS_DUNGEON_DEFAULTS = register("config_service_reports_dungeon_defaults", DungeonConfigTests::config_service_reports_dungeon_defaults);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WDA_TIER_LISTS_ARE_DISJOINT_AND_COMPLETE = register("wda_tier_lists_are_disjoint_and_complete", WdaStructureTests::wda_tier_lists_are_disjoint_and_complete);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WDA_FIND_ADVANCEMENTS_MAP_TO_TIERS = register("wda_find_advancements_map_to_tiers", WdaStructureTests::wda_find_advancements_map_to_tiers);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLACEMENT_FILTER_APPLIES_TIER_RADII = register("placement_filter_applies_tier_radii", PlacementFilterTests::placement_filter_applies_tier_radii);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLACEMENT_FILTER_REFUSES_DISABLED_AND_IGNORES_UNTIERED = register("placement_filter_refuses_disabled_and_ignores_untiered", PlacementFilterTests::placement_filter_refuses_disabled_and_ignores_untiered);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PROTECTION_CENTER_FOLLOWS_DIMENSION = register("protection_center_follows_dimension", PlacementFilterTests::protection_center_follows_dimension);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLACEMENT_MIXINS_ARE_APPLIED = register("placement_mixins_are_applied", PlacementMixinTests::placement_mixins_are_applied);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUNGEON_MOB_ATTACHMENT_ROUND_TRIPS = register("dungeon_mob_attachment_round_trips", DungeonMobAttachmentTests::dungeon_mob_attachment_round_trips);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLAYER_KNOWS_CHECKS_THE_CHEST_OPENER = register("player_knows_checks_the_chest_opener", LootConditionTests::player_knows_checks_the_chest_opener);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLAYER_KNOWS_STARTED_ACCEPTS_PARTIAL_RESEARCH = register("player_knows_started_accepts_partial_research", LootConditionTests::player_knows_started_accepts_partial_research);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PLAYER_KNOWS_USES_THE_KILLER_FOR_MOB_LOOT = register("player_knows_uses_the_killer_for_mob_loot", LootConditionTests::player_knows_uses_the_killer_for_mob_loot);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUNGEON_MOB_CONDITION_CHECKS_TIER = register("dungeon_mob_condition_checks_tier", LootConditionTests::dungeon_mob_condition_checks_tier);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUNGEON_LOOT_NEVER_INCLUDES_HALLOWED_UNLOCKS = register("dungeon_loot_never_includes_hallowed_unlocks", DungeonLootTests::dungeon_loot_never_includes_hallowed_unlocks);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> GATED_LOOT_FALLS_BACK_FOR_NOVICES = register("gated_loot_falls_back_for_novices", DungeonLootTests::gated_loot_falls_back_for_novices);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> GATED_LOOT_FALLS_BACK_WITHOUT_A_PLAYER = register("gated_loot_falls_back_without_a_player", DungeonLootTests::gated_loot_falls_back_without_a_player);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> GATED_LOOT_REWARDS_EXPERTS = register("gated_loot_rewards_experts", DungeonLootTests::gated_loot_rewards_experts);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> GATED_LOOT_SKIPS_ITEMS_THE_PLAYER_CANNOT_USE = register("gated_loot_skips_items_the_player_cannot_use", DungeonLootTests::gated_loot_skips_items_the_player_cannot_use);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WDA_LOOT_LISTS_ARE_DISJOINT_AND_SKIP_CONTAINERS = register("wda_loot_lists_are_disjoint_and_skip_containers", WdaLootTableListTests::wda_loot_lists_are_disjoint_and_skip_containers);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUNGEON_AFFIXES_LOAD_AND_RESOLVE = register("dungeon_affixes_load_and_resolve", DungeonAffixTests::dungeon_affixes_load_and_resolve);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> AFFIX_ROLLS_RESPECT_BUDGET_AND_GROUPS = register("affix_rolls_respect_budget_and_groups", DungeonAffixTests::affix_rolls_respect_budget_and_groups);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> BOLT_AFFIX_LIMITS_ARE_ENFORCED = register("bolt_affix_limits_are_enforced", DungeonAffixTests::bolt_affix_limits_are_enforced);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SPELL_GOAL_AIMS_AT_THE_TARGET = register("spell_goal_aims_at_the_target", CastDungeonSpellGoalTests::spell_goal_aims_at_the_target);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PROJECTILE_AIM_COMPENSATES_FOR_DROP = register("projectile_aim_compensates_for_drop", CastDungeonSpellGoalTests::projectile_aim_compensates_for_drop);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PROJECTILE_MODEL_MATCHES_REAL_FLIGHT = register("projectile_model_matches_real_flight", CastDungeonSpellGoalTests::projectile_model_matches_real_flight);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SPELL_GOAL_CASTS_ONCE_PER_TELEGRAPH = register("spell_goal_casts_once_per_telegraph", CastDungeonSpellGoalTests::spell_goal_casts_once_per_telegraph);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SPELL_GOAL_FIZZLES_WITHOUT_LINE_OF_SIGHT = register("spell_goal_fizzles_without_line_of_sight", CastDungeonSpellGoalTests::spell_goal_fizzles_without_line_of_sight);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SPELL_GOAL_HOLDS_FIRE_WHEN_ARC_IS_BLOCKED = register("spell_goal_holds_fire_when_arc_is_blocked", CastDungeonSpellGoalTests::spell_goal_holds_fire_when_arc_is_blocked);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SPELL_GOAL_RUNS_ALONGSIDE_A_WITCHS_OWN_ATTACK = register("spell_goal_runs_alongside_a_witchs_own_attack", CastDungeonSpellGoalTests::spell_goal_runs_alongside_a_witchs_own_attack);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SPAWNER_MOBS_AND_THEIR_MOUNTS_ARE_MARKED_PENDING = register("spawner_mobs_and_their_mounts_are_marked_pending", DungeonMobTests::spawner_mobs_and_their_mounts_are_marked_pending);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> PENDING_MOBS_OUTSIDE_DUNGEONS_LOSE_THE_MARK = register("pending_mobs_outside_dungeons_lose_the_mark", DungeonMobTests::pending_mobs_outside_dungeons_lose_the_mark);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STACK_PRIMARY_IGNORES_NON_MOB_PASSENGERS = register("stack_primary_ignores_non_mob_passengers", DungeonMobTests::stack_primary_ignores_non_mob_passengers);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> STACK_PRIMARY_IS_THE_MOB_WITH_THE_MOST_AFFIXES = register("stack_primary_is_the_mob_with_the_most_affixes", DungeonMobTests::stack_primary_is_the_mob_with_the_most_affixes);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> JOCKEY_RIDER_IS_THE_STACK_PRIMARY = register("jockey_rider_is_the_stack_primary", DungeonMobTests::jockey_rider_is_the_stack_primary);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> LONE_DUNGEON_MOB_IS_PRIMARY = register("lone_dungeon_mob_is_primary", DungeonMobTests::lone_dungeon_mob_is_primary);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MISSING_AFFIX_IDS_ARE_SKIPPED = register("missing_affix_ids_are_skipped", DungeonMobTests::missing_affix_ids_are_skipped);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> SPELL_GOAL_IS_ADDED_ONCE = register("spell_goal_is_added_once", DungeonMobTests::spell_goal_is_added_once);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> AFFIXES_ENCHANT_NAME_AND_LOCK_DROPS = register("affixes_enchant_name_and_lock_drops", DungeonMobTests::affixes_enchant_name_and_lock_drops);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DIFFICULTY_SCALING_MATCHES_VANILLA = register("difficulty_scaling_matches_vanilla", DungeonDamageTests::difficulty_scaling_matches_vanilla);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUNGEON_SPELLS_USE_AFFIX_DAMAGE_AGAINST_PLAYERS = register("dungeon_spells_use_affix_damage_against_players", DungeonDamageTests::dungeon_spells_use_affix_damage_against_players);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUNGEON_SPELLS_DO_NOT_HURT_OTHER_MOBS = register("dungeon_spells_do_not_hurt_other_mobs", DungeonDamageTests::dungeon_spells_do_not_hurt_other_mobs);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> OTHER_DAMAGE_IS_LEFT_ALONE = register("other_damage_is_left_alone", DungeonDamageTests::other_damage_is_left_alone);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUNGEON_SPELLS_HIT_PLAYERS_THROUGH_THE_DAMAGE_EVENT = register("dungeon_spells_hit_players_through_the_damage_event", DungeonDamageTests::dungeon_spells_hit_players_through_the_damage_event);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ON_HIT_EFFECTS_APPLY_TO_DIRECT_MELEE_ONLY = register("on_hit_effects_apply_to_direct_melee_only", DungeonDamageTests::on_hit_effects_apply_to_direct_melee_only);
    public static final IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DUNGEON_DAMAGE_IS_INERT_WHEN_MOB_MAGIC_IS_OFF = register("dungeon_damage_is_inert_when_mob_magic_is_off", DungeonDamageTests::dungeon_damage_is_inert_when_mob_magic_is_off);

    private static IRegistryItem<Consumer<GameTestHelper>, Consumer<GameTestHelper>> register(String name, Consumer<GameTestHelper> function) {
        return ServicesPMX.TEST_FUNCTIONS_REGISTRY.register(name, () -> function);
    }
}
