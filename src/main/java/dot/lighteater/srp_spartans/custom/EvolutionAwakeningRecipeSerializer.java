package dot.lighteater.srp_spartans.custom;

import com.google.gson.JsonObject;

import dot.lighteater.srp_spartans.custom.EvolutionAwakeningRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.util.GsonHelper;

import javax.annotation.Nullable;

public class EvolutionAwakeningRecipeSerializer
        implements RecipeSerializer<EvolutionAwakeningRecipe> {

    @Override
    public EvolutionAwakeningRecipe fromJson(
            ResourceLocation recipeId,
            JsonObject json
    ) {

        Ingredient template = Ingredient.fromJson(
                GsonHelper.getAsJsonObject(json, "template")
        );

        Ingredient base = Ingredient.fromJson(
                GsonHelper.getAsJsonObject(json, "base")
        );

        Ingredient addition = Ingredient.fromJson(
                GsonHelper.getAsJsonObject(json, "addition")
        );

        return new EvolutionAwakeningRecipe(
                recipeId,
                template,
                base,
                addition
        );
    }

    @Nullable
    @Override
    public EvolutionAwakeningRecipe fromNetwork(
            ResourceLocation recipeId,
            FriendlyByteBuf buffer
    ) {

        Ingredient template = Ingredient.fromNetwork(buffer);
        Ingredient base = Ingredient.fromNetwork(buffer);
        Ingredient addition = Ingredient.fromNetwork(buffer);

        return new EvolutionAwakeningRecipe(
                recipeId,
                template,
                base,
                addition
        );
    }

    @Override
    public void toNetwork(
            FriendlyByteBuf buffer,
            EvolutionAwakeningRecipe recipe
    ) {

        recipe.getTemplate().toNetwork(buffer);
        recipe.getBase().toNetwork(buffer);
        recipe.getAddition().toNetwork(buffer);
    }
}
