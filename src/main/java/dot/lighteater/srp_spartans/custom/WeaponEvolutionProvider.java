package dot.lighteater.srp_spartans.custom;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import dot.lighteater.srp_spartans.item.ModSpartanWeaponry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class WeaponEvolutionProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final PackOutput output;

    private final Map<ResourceLocation, EvolutionEntry> evolutions =
            new LinkedHashMap<>();

    public WeaponEvolutionProvider(PackOutput output) {
        this.output = output;

        registerEvolutions();
    }

    private void registerEvolutions() {

        for (WeaponConfig config : ModSpartanWeaponry.CONFIGS) {
            add(
                    config.livingMaterial.getMaterialName() + "_" +config.type.name().toLowerCase(),
                    config.sentientMaterial.getMaterialName() + "_" +config.type.name().toLowerCase(),
                    20000.0,
                    false,
                    ""
            );
        }

        for (WeaponConfig config : ModSpartanWeaponry.CONFIGS) {
            add(
                    "diamond_" +config.type.name().toLowerCase(),
                    config.livingMaterial.getMaterialName() + "_" +config.type.name().toLowerCase(),
                    5000.0,
                    true,
                    "spartanweaponry"
            );
        }

        add(
                ModSpartanWeaponry.LIVING_BUCKLER.getId().getPath(),
                ModSpartanWeaponry.SENTIENT_BUCKLER.getId().getPath(),
                20000.0,
                false,
                ""
        );

        add(
                ModSpartanWeaponry.LIVING_IMPALER.getId().getPath(),
                ModSpartanWeaponry.SENTIENT_IMPALER.getId().getPath(),
                20000.0,
                false,
                ""
        );

        add(
                ModSpartanWeaponry.LIVING_GAUNTLET.getId().getPath(),
                ModSpartanWeaponry.SENTIENT_GAUNTLET.getId().getPath(),
                20000.0,
                false,
                ""
        );
    }

    private void add(
            String sourceItem,
            String evolvedItem,
            double evolutionAmount,
            boolean evolutionTagRequired,
            String additionalID
    ) {
        ResourceLocation sourceId = ResourceLocation.fromNamespaceAndPath(
                additionalID, sourceItem
        );

        if (additionalID.isEmpty()) {
            sourceId =
                    ResourceLocation.fromNamespaceAndPath(
                            "srp_spartans",
                            sourceItem
                    );
        }

        ResourceLocation evolvedId =
                ResourceLocation.fromNamespaceAndPath(
                        "srp_spartans",
                        evolvedItem
                );

        evolutions.put(
                sourceId,
                new EvolutionEntry(
                        evolvedId,
                        evolutionAmount,
                        evolutionTagRequired
                )
        );
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        PackOutput.PathProvider pathProvider =
                output.createPathProvider(
                        PackOutput.Target.DATA_PACK,
                        "weapon_evolutions"
                );

        CompletableFuture<?>[] futures =
                evolutions.entrySet()
                        .stream()
                        .map(entry -> {
                            ResourceLocation sourceId = entry.getKey();
                            EvolutionEntry evolution = entry.getValue();

                            JsonObject json = new JsonObject();

                            json.addProperty(
                                    "evolvedItem",
                                    evolution.evolvedItem.toString()
                            );

                            json.addProperty(
                                    "evolutionAmount",
                                    evolution.evolutionAmount
                            );

                            json.addProperty(
                                    "evolutionTagRequired",
                                    evolution.evolutionTagRequired
                            );

                            return DataProvider.saveStable(
                                    cache,
                                    json,
                                    pathProvider.json(sourceId)
                            );
                        })
                        .toArray(CompletableFuture[]::new);

        return CompletableFuture.allOf(futures);
    }

    @Override
    public String getName() {
        return "Weapon Evolutions";
    }

    private static class EvolutionEntry {

        private final ResourceLocation evolvedItem;
        private final double evolutionAmount;
        private final boolean evolutionTagRequired;

        private EvolutionEntry(
                ResourceLocation evolvedItem,
                double evolutionAmount,
                boolean evolutionTagRequired
        ) {
            this.evolvedItem = evolvedItem;
            this.evolutionAmount = evolutionAmount;
            this.evolutionTagRequired = evolutionTagRequired;
        }
    }
}