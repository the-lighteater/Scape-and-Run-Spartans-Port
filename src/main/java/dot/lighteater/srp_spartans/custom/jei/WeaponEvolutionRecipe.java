
package dot.lighteater.srp_spartans.custom.jei;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class WeaponEvolutionRecipe {

    private final ResourceLocation sourceId;
    private final ItemStack source;
    private final ItemStack evolved;
    private final double evolutionAmount;
    private final boolean evolutionTagRequired;

    public WeaponEvolutionRecipe(
            ResourceLocation sourceId,
            ItemStack source,
            ItemStack evolved,
            double evolutionAmount,
            boolean evolutionTagRequired
    ) {
        this.sourceId = sourceId;
        this.source = source;
        this.evolved = evolved;
        this.evolutionAmount = evolutionAmount;
        this.evolutionTagRequired = evolutionTagRequired;
    }

    public ResourceLocation getSourceId() {
        return sourceId;
    }

    public ItemStack getSource() {
        return source;
    }

    public ItemStack getEvolved() {
        return evolved;
    }

    public double getEvolutionAmount() {
        return evolutionAmount;
    }

    public boolean isEvolutionTagRequired() {
        return evolutionTagRequired;
    }
}
