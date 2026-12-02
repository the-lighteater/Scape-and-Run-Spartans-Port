
package dot.lighteater.srp_spartans.custom;

import dot.lighteater.srp_spartans.SRPSpartans;

import net.minecraft.world.item.crafting.RecipeSerializer;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.core.registries.Registries;

public class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(
                    Registries.RECIPE_SERIALIZER,
                    SRPSpartans.MODID
            );

    public static final RegistryObject<RecipeSerializer<EvolutionAwakeningRecipe>>
            EVOLUTION_AWAKENING_SERIALIZER =
            RECIPE_SERIALIZERS.register(
                    "evolution_awakening",
                    EvolutionAwakeningRecipeSerializer::new
            );

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
