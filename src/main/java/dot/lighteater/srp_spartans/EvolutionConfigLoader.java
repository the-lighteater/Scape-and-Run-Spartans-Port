package dot.lighteater.srp_spartans;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

public class EvolutionConfigLoader extends SimpleJsonResourceReloadListener {

    public static final Gson GSON = new Gson();

    public static final Map<ResourceLocation, EvolutionData> EVOLUTIONS = new HashMap<>();

    public EvolutionConfigLoader() {
        super(GSON, "weapon_evolutions");
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> object,
            ResourceManager resourceManager,
            ProfilerFiller profiler
    ) {
        EVOLUTIONS.clear();

        for (Map.Entry<ResourceLocation, JsonElement> entry : object.entrySet()) {
            ResourceLocation sourceItemId = entry.getKey();

            try {
                EvolutionData evolution = GSON.fromJson(
                        entry.getValue(),
                        EvolutionData.class
                );

                if (evolution == null) {
                    SRPSpartans.LOGGER.error(
                            "[Evolution Loader] Empty configuration: {}",
                            sourceItemId
                    );
                    continue;
                }

                if (evolution.evolvedItem == null || evolution.evolvedItem.isBlank()) {
                    SRPSpartans.LOGGER.error(
                            "[Evolution Loader] Missing evolvedItem for {}",
                            sourceItemId
                    );
                    continue;
                }

                if (evolution.evolutionAmount <= 0) {
                    SRPSpartans.LOGGER.error(
                            "[Evolution Loader] Invalid evolutionAmount for {}: {}",
                            sourceItemId,
                            evolution.evolutionAmount
                    );
                    continue;
                }

                EVOLUTIONS.put(sourceItemId, evolution);

                SRPSpartans.LOGGER.info(
                        "[Evolution Loader] Loaded {} -> {} | Damage: {} | Tag Required: {}",
                        sourceItemId,
                        evolution.evolvedItem,
                        evolution.evolutionAmount,
                        evolution.evolutionTagRequired
                );

            } catch (Exception e) {
                SRPSpartans.LOGGER.error(
                        "[Evolution Loader] Failed to load {}",
                        sourceItemId,
                        e
                );
            }
        }

        SRPSpartans.LOGGER.info(
                "[Evolution Loader] Loaded {} weapon evolutions",
                EVOLUTIONS.size()
        );
    }
}