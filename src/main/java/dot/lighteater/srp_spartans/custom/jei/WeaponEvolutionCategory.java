
package dot.lighteater.srp_spartans.custom.jei;

import dot.lighteater.srp_spartans.SRPSpartans;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.helpers.IGuiHelper;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Items;

public class WeaponEvolutionCategory
        implements IRecipeCategory<WeaponEvolutionRecipe> {

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(
                    SRPSpartans.MODID,
                    "weapon_evolution"
            );

    public static final RecipeType<WeaponEvolutionRecipe> RECIPE_TYPE =
            new RecipeType<>(UID, WeaponEvolutionRecipe.class);

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotDrawable;


    public WeaponEvolutionCategory(IGuiHelper guiHelper) {

        this.background = guiHelper.createBlankDrawable(100, 52);

        this.slotDrawable = guiHelper.getSlotDrawable();

        this.icon = guiHelper.createDrawableItemStack(
                Items.NETHER_STAR.getDefaultInstance()
        );
    }

    @Override
    public RecipeType<WeaponEvolutionRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(
                "jei.srp_spartans.weapon_evolution"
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
    public int getWidth() {
        return 100;
    }

    @Override
    public int getHeight() {
        return 52;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            WeaponEvolutionRecipe recipe,
            IFocusGroup focuses
    ) {

        // Original weapon.
        builder.addSlot(
                mezz.jei.api.recipe.RecipeIngredientRole.INPUT,
                5,
                8
        ).addItemStack(recipe.getSource()).setBackground(slotDrawable, -1, -1);

        // Evolved weapon.
        builder.addSlot(
                mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT,
                80,
                8
        ).addItemStack(recipe.getEvolved()).setBackground(slotDrawable, -1, -1);
    }

    @Override
    public void draw(
            WeaponEvolutionRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {

        Minecraft minecraft = Minecraft.getInstance();

        // Evolution arrow.
        guiGraphics.drawString(
                minecraft.font,
                "---->",
                36,
                12,
                0xFFFFFF,
                false
        );

        // Damage requirement.
        guiGraphics.drawCenteredString(
                minecraft.font,
                Component.literal(
                        String.format(
                                "Damage: %,.0f",
                                recipe.getEvolutionAmount()
                        )
                ), 50,
                29,
                0xFFFFFF
        );

        // Tag requirement.
        guiGraphics.drawCenteredString(
                minecraft.font,
                Component.literal(
                        recipe.isEvolutionTagRequired()
                                ? "Awakening Required"
                                : "No Awakening Needed"
                ),
                50,
                38,
                recipe.isEvolutionTagRequired()
                        ? 0xFF5555
                        : 0x55FF55
        );
    }
}
