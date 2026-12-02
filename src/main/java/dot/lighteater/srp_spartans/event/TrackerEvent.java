
package dot.lighteater.srp_spartans.event;

import dot.lighteater.srp_spartans.EvolutionConfigLoader;
import dot.lighteater.srp_spartans.EvolutionData;
import dot.lighteater.srp_spartans.SRPSpartans;
import dot.lighteater.srp_spartans.custom.EvolutionAwakeningRecipe;
import dot.lighteater.srp_spartans.item.ChargedShieldItem;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = SRPSpartans.MODID)
public class TrackerEvent {

    private static final String DAMAGE_KEY = "total_damage_dealt";
    private static final String BLOCKED_DAMAGE_KEY = "BlockedDamage";

    private static final String EVOLUTION_ENABLED_KEY =
            EvolutionAwakeningRecipe.EVOLUTION_ENABLED_KEY;

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {

        ItemStack stack = event.getItemStack();

        if (stack.isEmpty()) {
            return;
        }

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());

        if (itemId == null) {
            return;
        }

        EvolutionData evolution =
                EvolutionConfigLoader.EVOLUTIONS.get(itemId);

        if (evolution == null || evolution.evolutionAmount <= 0.0) {
            return;
        }

        /*
         * Shield evolution tooltip.
         */
        if (stack.getItem() instanceof ShieldItem
                || stack.getItem() instanceof ChargedShieldItem) {

            addShieldEvolutionTooltip(event, stack, evolution);
            return;
        }

        /*
         * Awakening requirement.
         *
         * If awakening is required but the item has not been awakened,
         * display a status instead of evolution progress.
         */
        if (evolution.evolutionTagRequired) {

            CompoundTag tag = stack.getTag();

            boolean awakened = tag != null
                    && tag.getBoolean(EVOLUTION_ENABLED_KEY);

            if (!awakened) {
                addAwakeningRequiredTooltip(event);
                return;
            }
        }

        /*
         * Regular weapon evolution tooltip.
         */
        addWeaponEvolutionTooltip(event, stack, evolution);
    }

    /**
     * Displays that the weapon must be awakened before it can evolve.
     */
    private static void addAwakeningRequiredTooltip(
            ItemTooltipEvent event
    ) {

        event.getToolTip().add(
                Component.literal("Awakening Required")
                        .withStyle(ChatFormatting.DARK_PURPLE)
        );

        event.getToolTip().add(
                Component.literal(
                        "Smith this weapon with an Evolution Core"
                ).withStyle(ChatFormatting.GRAY)
        );

        event.getToolTip().add(
                Component.literal(
                        "and a Living Nucleus to awaken it."
                ).withStyle(ChatFormatting.GRAY)
        );
    }

    /**
     * Displays regular weapon evolution progress.
     */
    private static void addWeaponEvolutionTooltip(
            ItemTooltipEvent event,
            ItemStack stack,
            EvolutionData evolution
    ) {

        CompoundTag tag = stack.getTag();

        float total = tag != null
                ? tag.getFloat(DAMAGE_KEY)
                : 0.0F;

        float required = (float) evolution.evolutionAmount;

        float progress = Math.min(total / required, 1.0F);

        int segments = 10;
        int filled = (int) Math.floor(progress * segments);

        filled = Math.max(0, Math.min(segments, filled));

        String bar = "█".repeat(filled)
                + "░".repeat(segments - filled);

        // Evolution target.
        ResourceLocation evolvedItemId = ResourceLocation.tryParse(
                evolution.evolvedItem
        );

        if (evolvedItemId != null) {
            Item evolvedItem = ForgeRegistries.ITEMS.getValue(evolvedItemId);

            if (evolvedItem != null && evolvedItem != Items.AIR) {
                event.getToolTip().add(
                        Component.literal("Evolves into: ")
                                .withStyle(ChatFormatting.GRAY)
                                .append(
                                        evolvedItem.getDefaultInstance()
                                                .getHoverName()
                                                .copy()
                                                .withStyle(ChatFormatting.LIGHT_PURPLE)
                                )
                );
            }
        }

        // Evolution progress bar.
        event.getToolTip().add(
                Component.literal("Evolution: ")
                        .withStyle(ChatFormatting.GRAY)
                        .append(
                                Component.literal(bar)
                                        .withStyle(ChatFormatting.DARK_PURPLE)
                        )
                        .append(
                                Component.literal(" ")
                                        .append(
                                                Component.literal(
                                                        String.format(
                                                                "%.1f%%",
                                                                progress * 100.0F
                                                        )
                                                ).withStyle(ChatFormatting.LIGHT_PURPLE)
                                        )
                        )
        );

        // Damage progress.
        event.getToolTip().add(
                Component.literal("Damage: ")
                        .withStyle(ChatFormatting.GRAY)
                        .append(
                                Component.literal(
                                        String.format("%.1f", total)
                                ).withStyle(ChatFormatting.RED)
                        )
                        .append(
                                Component.literal(" / ")
                                        .withStyle(ChatFormatting.DARK_GRAY)
                        )
                        .append(
                                Component.literal(
                                        String.format("%.1f", required)
                                ).withStyle(ChatFormatting.DARK_GRAY)
                        )
        );
    }

    /**
     * Displays shield blocked-damage evolution progress.
     */
    private static void addShieldEvolutionTooltip(
            ItemTooltipEvent event,
            ItemStack stack,
            EvolutionData evolution
    ) {

        CompoundTag tag = stack.getTag();

        double total = tag != null
                ? tag.getDouble(BLOCKED_DAMAGE_KEY)
                : 0.0;

        double required = evolution.evolutionAmount;

        if (required <= 0.0) {
            return;
        }

        double progress = Math.min(total / required, 1.0);

        int segments = 10;
        int filled = (int) Math.floor(progress * segments);

        filled = Math.max(0, Math.min(segments, filled));

        String bar = "█".repeat(filled)
                + "░".repeat(segments - filled);

        // Shield evolution progress bar.
        event.getToolTip().add(
                Component.literal("Shield Evolution: ")
                        .withStyle(ChatFormatting.GRAY)
                        .append(
                                Component.literal(bar)
                                        .withStyle(ChatFormatting.BLUE)
                        )
        );

        // Blocked damage progress.
        event.getToolTip().add(
                Component.literal("Blocked Damage: ")
                        .withStyle(ChatFormatting.GRAY)
                        .append(
                                Component.literal(
                                        String.format("%.1f", total)
                                ).withStyle(ChatFormatting.AQUA)
                        )
                        .append(
                                Component.literal(" / ")
                                        .withStyle(ChatFormatting.DARK_GRAY)
                        )
                        .append(
                                Component.literal(
                                        String.format("%.1f", required)
                                ).withStyle(ChatFormatting.DARK_GRAY)
                        )
        );
    }
}
