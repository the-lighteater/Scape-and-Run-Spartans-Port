
package dot.lighteater.srp_spartans.item;

import dot.lighteater.srp_spartans.EvolutionConfigLoader;
import dot.lighteater.srp_spartans.EvolutionData;
import dot.lighteater.srp_spartans.SRPSpartans;
import dot.lighteater.srp_spartans.custom.EvolutionAwakeningRecipe;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = SRPSpartans.MODID)
public class WeaponEvoTracker {

    private static final String DAMAGE_KEY = "total_damage_dealt";

    private static final String EVOLUTION_ENABLED_KEY =
            EvolutionAwakeningRecipe.EVOLUTION_ENABLED_KEY;

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {

        // Must have an attacking entity.
        if (event.getSource().getEntity() == null) {
            return;
        }

        // Only players can progress weapon evolutions.
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }

        // Server-side only.
        if (player.level().isClientSide()) {
            return;
        }

        // Only track main-hand weapons.
        ItemStack weapon = player.getMainHandItem();

        if (weapon.isEmpty()) {
            return;
        }

        // Resolve the source weapon's evolution configuration.
        EvolutionData config = getEvolutionConfig(weapon.getItem());

        if (config == null) {
            return;
        }

        // Ignore non-positive damage.
        float dealt = event.getAmount();

        if (dealt <= 0.0F) {
            return;
        }

        CompoundTag tag = weapon.getOrCreateTag();

        /*
         * Awakening requirement:
         *
         * If this weapon requires awakening, it cannot accumulate
         * evolution damage until it has been awakened in the smithing table.
         *
         * Weapons that do not require awakening bypass this check.
         */
        if (config.evolutionTagRequired
                && !tag.getBoolean(EVOLUTION_ENABLED_KEY)) {

            return;
        }

        float previousTotal = tag.getFloat(DAMAGE_KEY);
        float total = previousTotal + dealt;

        tag.putFloat(DAMAGE_KEY, total);

        SRPSpartans.LOGGER.debug(
                "[Weapon Evolution] {} dealt {} damage with {} | Progress: {}/{}",
                player.getName().getString(),
                dealt,
                ForgeRegistries.ITEMS.getKey(weapon.getItem()),
                total,
                config.evolutionAmount
        );

        // Check whether the weapon has reached its evolution threshold.
        if (total >= config.evolutionAmount) {
            evolveWeapon(player, weapon, config);
        }
    }

    /**
     * Finds the evolution configuration for the source weapon.
     */
    private static EvolutionData getEvolutionConfig(Item item) {

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);

        if (itemId == null) {
            return null;
        }

        return EvolutionConfigLoader.EVOLUTIONS.get(itemId);
    }

    /**
     * Evolves the weapon into the item specified by the JSON.
     */
    private static void evolveWeapon(
            Player player,
            ItemStack oldWeapon,
            EvolutionData config
    ) {

        // Parse the target item ID from the JSON.
        ResourceLocation evolvedItemId = ResourceLocation.tryParse(
                config.evolvedItem
        );

        if (evolvedItemId == null) {
            SRPSpartans.LOGGER.error(
                    "[Weapon Evolution] Invalid evolved item ID: {}",
                    config.evolvedItem
            );
            return;
        }

        // Resolve the registered item.
        Item evolvedItem = ForgeRegistries.ITEMS.getValue(evolvedItemId);

        if (evolvedItem == null || evolvedItem == Items.AIR) {
            SRPSpartans.LOGGER.error(
                    "[Weapon Evolution] Evolved item does not exist: {}",
                    evolvedItemId
            );
            return;
        }

        // Create the evolved weapon.
        ItemStack evolved = evolvedItem.getDefaultInstance();

        // Preserve the original weapon's NBT.
        CompoundTag oldTag = oldWeapon.getTag();

        if (oldTag != null) {
            CompoundTag newTag = oldTag.copy();

            // Remove evolution progress from the evolved item.
            newTag.remove(DAMAGE_KEY);

            // Remove awakening state; the new item has its own evolution.
            newTag.remove(EVOLUTION_ENABLED_KEY);

            evolved.setTag(newTag);
        }

        // Replace the weapon in the player's main hand.
        player.setItemInHand(
                InteractionHand.MAIN_HAND,
                evolved
        );

        // Notify the player.
        player.displayClientMessage(
                Component.literal("Your weapon has evolved!"),
                true
        );

        SRPSpartans.LOGGER.info(
                "[Weapon Evolution] {} evolved {} into {}",
                player.getName().getString(),
                ForgeRegistries.ITEMS.getKey(oldWeapon.getItem()),
                evolvedItemId
        );
    }
}
