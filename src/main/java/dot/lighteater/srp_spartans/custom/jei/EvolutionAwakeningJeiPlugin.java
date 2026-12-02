package dot.lighteater.srp_spartans.custom.jei;

import dot.lighteater.srp_spartans.custom.EvolutionAwakeningRecipe;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class EvolutionAwakeningJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            new ResourceLocation("srp_spartans", "evolution_awakening");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(
            IRecipeCategoryRegistration registration
    ) {
        registration.addRecipeCategories(
                new EvolutionAwakeningCategory(
                        registration.getJeiHelpers().getGuiHelper()
                )
        );
    }

    @Override
    public void registerRecipes(
            IRecipeRegistration registration
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            return;
        }

        List<EvolutionAwakeningRecipe> recipes = new ArrayList<>();

        for (Recipe<?> recipe :
                minecraft.level.getRecipeManager().getRecipes()) {

            if (recipe instanceof EvolutionAwakeningRecipe awakeningRecipe) {
                recipes.add(awakeningRecipe);
            }
        }

        registration.addRecipes(
                EvolutionAwakeningCategory.RECIPE_TYPE,
                recipes
        );
    }
}