
package dot.lighteater.srp_spartans.custom.jei;

import dot.lighteater.srp_spartans.EvolutionConfigLoader;
import dot.lighteater.srp_spartans.EvolutionData;
import dot.lighteater.srp_spartans.SRPSpartans;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@JeiPlugin
public class WeaponEvolutionJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(
                    SRPSpartans.MODID,
                    "jei_plugin"
            );

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(
            IRecipeCategoryRegistration registration
    ) {

        registration.addRecipeCategories(
                new WeaponEvolutionCategory(
                        registration.getJeiHelpers().getGuiHelper()
                )
        );
    }

    @Override
    public void registerRecipes(
            IRecipeRegistration registration
    ) {

        List<WeaponEvolutionRecipe> recipes = new ArrayList<>();

        for (Map.Entry<ResourceLocation, EvolutionData> entry :
                EvolutionConfigLoader.EVOLUTIONS.entrySet()) {

            ResourceLocation sourceId = entry.getKey();
            EvolutionData evolution = entry.getValue();

            ResourceLocation evolvedId =
                    ResourceLocation.tryParse(evolution.evolvedItem);

            if (evolvedId == null) {
                SRPSpartans.LOGGER.error(
                        "[JEI] Invalid evolved item ID: {}",
                        evolution.evolvedItem
                );
                continue;
            }

            Item sourceItem = ForgeRegistries.ITEMS.getValue(sourceId);
            Item evolvedItem = ForgeRegistries.ITEMS.getValue(evolvedId);

            if (sourceItem == Items.AIR || evolvedItem == Items.AIR) {
                SRPSpartans.LOGGER.warn(
                        "[JEI] Skipping invalid evolution: {} -> {}",
                        sourceId,
                        evolvedId
                );
                continue;
            }

            recipes.add(
                    new WeaponEvolutionRecipe(
                            sourceId,
                            new ItemStack(sourceItem),
                            new ItemStack(evolvedItem),
                            evolution.evolutionAmount,
                            evolution.evolutionTagRequired
                    )
            );
        }

        registration.addRecipes(
                WeaponEvolutionCategory.RECIPE_TYPE,
                recipes
        );

        SRPSpartans.LOGGER.info(
                "[JEI] Registered {} weapon evolutions",
                recipes.size()
        );
    }
}
