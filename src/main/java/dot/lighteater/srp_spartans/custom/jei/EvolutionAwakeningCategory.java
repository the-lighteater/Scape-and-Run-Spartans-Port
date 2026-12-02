package dot.lighteater.srp_spartans.custom.jei;

import dot.lighteater.srp_spartans.custom.EvolutionAwakeningRecipe;

import dot.lighteater.srp_spartans.item.ModSpartanWeaponry;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class EvolutionAwakeningCategory
        implements IRecipeCategory<EvolutionAwakeningRecipe> {

    public static final RecipeType<EvolutionAwakeningRecipe> RECIPE_TYPE =
            RecipeType.create(
                    "srp_spartans",
                    "evolution_awakening",
                    EvolutionAwakeningRecipe.class
            );

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotDrawable;

    public EvolutionAwakeningCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(96, 36);

        this.slotDrawable = guiHelper.getSlotDrawable();

        this.icon = guiHelper.createDrawableItemStack(
                new ItemStack(ModSpartanWeaponry.EVOLUTION_CORE.get())
        );
    }

    @Override
    public RecipeType<EvolutionAwakeningRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(
                "jei.srp_spartans.evolution_awakening"
        );
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            EvolutionAwakeningRecipe recipe,
            IFocusGroup focuses
    ) {
        // Template - left
        builder.addSlot(RecipeIngredientRole.INPUT, 0, 10)
                .addIngredients(recipe.getTemplate()).setBackground(slotDrawable, -1, -1);

        // Weapon - middle
        builder.addSlot(RecipeIngredientRole.INPUT, 20, 10)
                .addIngredients(recipe.getBase()).setBackground(slotDrawable, -1, -1);

        // Addition - right
        builder.addSlot(RecipeIngredientRole.INPUT, 40, 10)
                .addIngredients(recipe.getAddition()).setBackground(slotDrawable, -1, -1);

        // Awakened weapon - output
        ItemStack output = getOutput(recipe);

        if (!output.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 76, 10)
                    .addItemStack(output).setBackground(slotDrawable, -1, -1);
        }
    }

    @Override
    public void draw(
            EvolutionAwakeningRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                "→",
                62,
                14,
                0x404040,
                false
        );
    }

    private ItemStack getOutput(EvolutionAwakeningRecipe recipe) {
        ItemStack[] baseItems = recipe.getBase().getItems();

        if (baseItems.length == 0) {
            return ItemStack.EMPTY;
        }

        ItemStack output = baseItems[0].copy();

        output.getOrCreateTag().putBoolean(
                EvolutionAwakeningRecipe.EVOLUTION_ENABLED_KEY,
                true
        );

        output.getOrCreateTag().putFloat(
                EvolutionAwakeningRecipe.DAMAGE_KEY,
                0.0F
        );

        return output;
    }
}