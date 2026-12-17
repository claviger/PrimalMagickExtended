package com.claviger.primalmagickextended.test.affinities;

import com.claviger.primalmagickextended.common.affinities.GeneratedAffinities;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.verdantartifice.primalmagick.common.affinities.AbstractAffinity;
import com.verdantartifice.primalmagick.common.affinities.AffinityManager;
import com.verdantartifice.primalmagick.common.affinities.IAffinity;
import com.verdantartifice.primalmagick.common.affinities.ItemAffinity;
import com.verdantartifice.primalmagick.common.commands.PrimalMagickCommand;
import com.verdantartifice.primalmagick.common.sources.SourceList;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tests for generated affinities, which run when the test server starts.
 */
public class GeneratedAffinityTests extends AbstractBaseTest {
    private static final Identifier PALE_OAK_LOG = Identifier.withDefaultNamespace("pale_oak_log");

    /**
     * Primal Magick's data covers every natural block in vanilla, so a vanilla test world generates nothing. To test
     * generation, this hides Primal Magick's affinity for one item, regenerates, runs the checks, and then restores
     * Primal Magick's affinities and regenerates again. It all runs on the server thread within one call, and
     * Primal Magick clears its affinity caches on each replacement, so no other test sees the hidden state.
     */
    private static void withoutDataAffinity(MinecraftServer server, Identifier item, Runnable checks) {
        AffinityManager manager = AffinityManager.getInstance();
        List<AbstractAffinity<?, ?>> original = List.copyOf(manager.getAllAffinities());
        manager.replaceAffinities(original.stream()
                .filter(affinity -> !(affinity instanceof ItemAffinity && affinity.getTarget().identifier().equals(item)))
                .toList());
        try {
            GeneratedAffinities.regenerate(server);
            checks.run();
        } finally {
            manager.replaceAffinities(original);
            GeneratedAffinities.regenerate(server);
        }
    }

    public static void generated_affinities_are_registered_and_yield_to_data(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        GeneratedAffinities.Run run = GeneratedAffinities.lastRun();
        assertTrue(helper, run != null, "Affinities were not generated when the server started");

        // A data pack entry always wins: nothing it defines is generated
        Set<Identifier> dataTargets = dataPackItemTargets(server);
        for (Identifier id : run.generated().keySet()) {
            assertFalse(helper, dataTargets.contains(id), "Generated an affinity for " + id + ", which a data pack defines");
        }

        // Every generated affinity is what Primal Magick now reports
        run.generated().forEach((id, generated) ->
                assertValueEqual(helper, generated.total(), total(server, id), "Primal Magick's affinity of generated " + id));

        // A data pack entry is unchanged: oak log is earth 10, sun 10 in Primal Magick's data
        assertValueEqual(helper, SourceList.builder().withEarth(10).withSun(10).build(), total(server, Identifier.withDefaultNamespace("oak_log")), "Oak log affinity");

        // The pale oak log is a tagged log; without its affinity in Primal Magick's data, it is based on the oak log
        withoutDataAffinity(server, PALE_OAK_LOG, () -> {
            GeneratedAffinities.Run hiddenRun = GeneratedAffinities.lastRun();
            assertTrue(helper, hiddenRun != null, "Affinities were not regenerated");
            GeneratedAffinities.Generated paleOak = hiddenRun.generated().get(PALE_OAK_LOG);
            assertTrue(helper, paleOak != null, "No affinity generated for " + PALE_OAK_LOG);
            assertValueEqual(helper, Identifier.withDefaultNamespace("oak_log"), paleOak.base(), "Base of " + PALE_OAK_LOG);
            assertValueEqual(helper, paleOak.total(), total(server, PALE_OAK_LOG), "Primal Magick's affinity of generated " + PALE_OAK_LOG);
        });
        helper.succeed();
    }

    public static void rounded_down_crafts_of_generated_items_get_one_of_each_source(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        // Pale oak planks get their affinity from the generated pale oak log through Primal Magick's recipe scan. A slab
        // (6 from 3 planks) and a button (1 from 1 plank) would round down to nothing; each gets 1 of every plank source.
        withoutDataAffinity(server, PALE_OAK_LOG, () -> {
            SourceList planks = total(server, Identifier.withDefaultNamespace("pale_oak_planks"));
            assertFalse(helper, planks.isEmpty(), "Pale oak planks have no affinity");
            SourceList.Builder expected = SourceList.builder();
            planks.getSources().forEach(source -> expected.with(source, 1));
            assertValueEqual(helper, expected.build(), total(server, Identifier.withDefaultNamespace("pale_oak_slab")), "Pale oak slab affinity");
            assertValueEqual(helper, expected.build(), total(server, Identifier.withDefaultNamespace("pale_oak_button")), "Pale oak button affinity");
        });
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    public static void lint_still_lists_items_with_only_a_generated_affinity(GameTestHelper helper) {
        // Without a data pack affinity, the pale oak log has no recipe, so Primal Magick's lint must keep listing it for
        // data pack authors even though it now has a generated affinity; excluding its namespace still drops it
        Item paleOakLog = BuiltInRegistries.ITEM.getValue(PALE_OAK_LOG);
        ServerLevel level = helper.getLevel();
        withoutDataAffinity(level.getServer(), PALE_OAK_LOG, () -> {
            try {
                Method lint = PrimalMagickCommand.class.getDeclaredMethod("listSourcelessItems", ServerLevel.class, Collection.class);
                lint.setAccessible(true);
                List<Item> all = (List<Item>) lint.invoke(null, level, null);
                List<Item> notVanilla = (List<Item>) lint.invoke(null, level, List.of(Identifier.DEFAULT_NAMESPACE));
                assertTrue(helper, all.contains(paleOakLog), "Lint does not list the pale oak log");
                assertFalse(helper, notVanilla.contains(paleOakLog), "Lint lists the pale oak log although its namespace is excluded");
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not run Primal Magick's lint", e);
            }
        });
        helper.succeed();
    }

    private static SourceList total(MinecraftServer server, Identifier id) {
        ServerLevel level = server.overworld();
        IAffinity<?> affinity = AffinityManager.getInstance().getOrGenerateItemAffinityAsync(id, level, new ArrayList<>()).join();
        return affinity == null ? SourceList.EMPTY : affinity.getTotalAsync(level, new ArrayList<>()).join();
    }

    /** The targets of every item affinity file in the loaded data packs. */
    private static Set<Identifier> dataPackItemTargets(MinecraftServer server) {
        Set<Identifier> retVal = new HashSet<>();
        server.getResourceManager().listResources("affinities", id -> id.getPath().endsWith(".json")).values().forEach(resource -> {
            JsonElement json = readJson(resource);
            if (json.isJsonObject()) {
                JsonObject object = json.getAsJsonObject();
                if ("primalmagick:item".equals(object.has("type") ? object.get("type").getAsString() : null) && object.has("target")) {
                    retVal.add(Identifier.parse(object.get("target").getAsString()));
                }
            }
        });
        return retVal;
    }

    private static JsonElement readJson(Resource resource) {
        try (Reader reader = resource.openAsReader()) {
            return JsonParser.parseReader(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
