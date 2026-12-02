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

public class WeaponAwakeningProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final String MODID = "srp_spartans";
    private static final String WEAPON_MODID = "spartanweaponry";

    private static final String EVOLUTION_CORE = "evolution_core";
    private static final String LIVING_NUCLEUS = "living_nucleus";

    private final PackOutput output;

    private final Map<ResourceLocation, AwakeningRecipe> recipes =
            new LinkedHashMap<>();

    public WeaponAwakeningProvider(PackOutput output) {
        this.output = output;

        registerRecipes();
    }

    /*
     * Registers awakening recipes for the diamond versions
     * of every weapon in CONFIGS.
     */
    private void registerRecipes() {

        for (WeaponConfig config : ModSpartanWeaponry.CONFIGS) {

            String diamondWeapon = "diamond_" + config.type.name().toLowerCase();

            add(diamondWeapon);
        }
    }

    /*
     * Adds a weapon awakening recipe.
     *
     * Base:
     *     Diamond weapon
     *
     * Template:
     *     Evolution Core
     *
     * Addition:
     *     Living Nucleus
     */
    private void add(String weaponName) {

        ResourceLocation baseWeapon = ResourceLocation.fromNamespaceAndPath(
                WEAPON_MODID,
                weaponName
        );

        ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(
                MODID,
                "awakening/" + weaponName
        );

        recipes.put(recipeId, new AwakeningRecipe(
                baseWeapon,
                ResourceLocation.fromNamespaceAndPath(MODID, EVOLUTION_CORE),
                ResourceLocation.fromNamespaceAndPath(MODID, LIVING_NUCLEUS)
        ));
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {

        PackOutput.PathProvider pathProvider =
                output.createPathProvider(
                        PackOutput.Target.DATA_PACK,
                        "recipes"
                );

        CompletableFuture<?>[] futures =
                recipes.entrySet()
                        .stream()
                        .map(entry -> {

                            ResourceLocation weaponId = entry.getKey();
                            AwakeningRecipe recipe = entry.getValue();

                            JsonObject json = new JsonObject();

                            json.addProperty(
                                    "type",
                                    MODID + ":evolution_awakening"
                            );

                            JsonObject template = new JsonObject();
                            template.addProperty(
                                    "item",
                                    recipe.template.toString()
                            );

                            JsonObject base = new JsonObject();
                            base.addProperty(
                                    "item",
                                    recipe.base.toString()
                            );

                            JsonObject addition = new JsonObject();
                            addition.addProperty(
                                    "item",
                                    recipe.addition.toString()
                            );

                            json.add("template", template);
                            json.add("base", base);
                            json.add("addition", addition);

                            ResourceLocation recipeId =
                                    ResourceLocation.fromNamespaceAndPath(
                                            MODID,
                                            "awakening/" + weaponId.getPath()
                                    );

                            return DataProvider.saveStable(
                                    cache,
                                    json,
                                    pathProvider.json(recipeId)
                            );
                        })
                        .toArray(CompletableFuture[]::new);

        return CompletableFuture.allOf(futures);
    }

    @Override
    public String getName() {
        return "Weapon Awakening Recipes";
    }

    private static class AwakeningRecipe {

        private final ResourceLocation base;
        private final ResourceLocation template;
        private final ResourceLocation addition;

        private AwakeningRecipe(
                ResourceLocation base,
                ResourceLocation template,
                ResourceLocation addition
        ) {
            this.base = base;
            this.template = template;
            this.addition = addition;
        }
    }
}