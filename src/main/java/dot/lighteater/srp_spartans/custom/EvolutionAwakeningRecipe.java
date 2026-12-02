
package dot.lighteater.srp_spartans.custom;

import dot.lighteater.srp_spartans.EvolutionConfigLoader;
import dot.lighteater.srp_spartans.EvolutionData;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.registries.ForgeRegistries;

public class EvolutionAwakeningRecipe implements SmithingRecipe {

    public static final String EVOLUTION_ENABLED_KEY = "EvolutionEnabled";
    public static final String DAMAGE_KEY = "total_damage_dealt";

    private final ResourceLocation id;

    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;

    public EvolutionAwakeningRecipe(
            ResourceLocation id,
            Ingredient template,
            Ingredient base,
            Ingredient addition
    ) {
        this.id = id;
        this.template = template;
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(Container container, Level level) {

        ItemStack templateStack = container.getItem(0);
        ItemStack baseStack = container.getItem(1);
        ItemStack additionStack = container.getItem(2);

        if (!template.test(templateStack)) {
            return false;
        }

        if (!base.test(baseStack)) {
            return false;
        }

        if (!addition.test(additionStack)) {
            return false;
        }

        if (baseStack.isEmpty()) {
            return false;
        }

        // Prevent awakening a weapon that has already been awakened.
        CompoundTag tag = baseStack.getTag();

        if (tag != null && tag.getBoolean(EVOLUTION_ENABLED_KEY)) {
            return false;
        }

        ResourceLocation itemId =
                ForgeRegistries.ITEMS.getKey(baseStack.getItem());

        if (itemId == null) {
            return false;
        }

        EvolutionData evolution =
                EvolutionConfigLoader.EVOLUTIONS.get(itemId);

        if (evolution == null) {
            return false;
        }

        // Only weapons configured to require awakening can use this recipe.
        return evolution.evolutionTagRequired;
    }

    @Override
    public ItemStack assemble(
            Container container,
            RegistryAccess registryAccess
    ) {

        ItemStack baseStack = container.getItem(1);

        if (baseStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // Preserve the weapon, enchantments, durability, and existing NBT.
        ItemStack result = baseStack.copy();

        CompoundTag tag = result.getOrCreateTag();

        tag.putBoolean(EVOLUTION_ENABLED_KEY, true);
        tag.putFloat(DAMAGE_KEY, 0.0F);

        return result;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeType.SMITHING;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.EVOLUTION_AWAKENING_SERIALIZER.get();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();

        ingredients.add(template);
        ingredients.add(base);
        ingredients.add(addition);

        return ingredients;
    }

    public Ingredient getTemplate() {
        return template;
    }

    public Ingredient getBase() {
        return base;
    }

    public Ingredient getAddition() {
        return addition;
    }
}
