package dot.lighteater.srp_spartans.item;

import dot.lighteater.srp_spartans.EvolutionConfigLoader;
import dot.lighteater.srp_spartans.EvolutionData;
import dot.lighteater.srp_spartans.SRPSpartans;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;

import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import static dot.lighteater.srp_spartans.item.ModSpartanWeaponry.*;

@Mod.EventBusSubscriber(modid = SRPSpartans.MODID)
public class ShieldEvents {

    private static final double CHARGE_THRESHOLD = 10.0;

    private static final String BLOCKED_DAMAGE_KEY = "BlockedDamage";
    private static final String BLOCKED_INSTANCE_KEY = "BlockedDamageInstance";
    private static final String CHARGED_KEY = "Charged";

    @SubscribeEvent
    public static void onPlayerBlock(LivingAttackEvent event) {

        if (event.isCanceled()) return;

        if (!(event.getEntity() instanceof Player player)) return;

        if (player.level().isClientSide()) return;

        ItemStack shieldStack = player.getUseItem();

        if (shieldStack.isEmpty()) return;

        if (!(shieldStack.getItem() instanceof ShieldItem)
                && !(shieldStack.getItem() instanceof ChargedShieldItem)) {
            return;
        }

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(shieldStack.getItem());

        if (itemId == null || !itemId.getNamespace().equals(SRPSpartans.MODID)) {
            return;
        }

        CompoundTag tag = shieldStack.getOrCreateTag();

        // Track total blocked damage.
        double blocked = tag.getDouble(BLOCKED_DAMAGE_KEY);
        blocked += event.getAmount();

        tag.putDouble(BLOCKED_DAMAGE_KEY, blocked);

        /*
         * Charged shield tracking
         */
        if (shieldStack.getItem() instanceof ChargedShieldItem) {

            double blockedInstance = tag.getDouble(BLOCKED_INSTANCE_KEY);
            blockedInstance += event.getAmount();

            tag.putDouble(BLOCKED_INSTANCE_KEY, blockedInstance);

            if (blockedInstance >= CHARGE_THRESHOLD) {
                tag.putBoolean(CHARGED_KEY, true);
            }
        }

        /*
         * Shield evolution
         */
        EvolutionData evolution = EvolutionConfigLoader.EVOLUTIONS.get(itemId);

        if (evolution == null || evolution.evolutionAmount <= 0.0) {
            return;
        }

        if (blocked >= evolution.evolutionAmount) {

            InteractionHand hand;

            if (player.getMainHandItem() == shieldStack) {
                hand = InteractionHand.MAIN_HAND;
            } else {
                hand = InteractionHand.OFF_HAND;
            }

            evolveShield(player, shieldStack, hand, evolution);
        }
    }

    private static void evolveShield(
            Player player,
            ItemStack oldShield,
            InteractionHand hand,
            EvolutionData evolution
    ) {
        if (evolution.evolvedItem == null) {
            return;
        }

        ItemStack evolved = ForgeRegistries.ITEMS
                .getValue(ResourceLocation.parse(evolution.evolvedItem))
                .getDefaultInstance();

        if (evolved.isEmpty()) {
            return;
        }

        CompoundTag oldTag = oldShield.getTag();

        if (oldTag != null) {

            CompoundTag newTag = oldTag.copy();

            newTag.remove(BLOCKED_DAMAGE_KEY);
            newTag.remove(BLOCKED_INSTANCE_KEY);
            newTag.remove(CHARGED_KEY);

            evolved.setTag(newTag);
        }

        player.setItemInHand(hand, evolved);
    }

    @SubscribeEvent
    public static void onStopUsingShield(
            LivingEntityUseItemEvent.Stop event
    ) {
        if (!(event.getEntity() instanceof Player player)) return;

        ItemStack stack = event.getItem();

        if (!(stack.getItem() instanceof ChargedShieldItem)) return;

        CompoundTag tag = stack.getOrCreateTag();

        if (!tag.getBoolean(CHARGED_KEY)) return;

        ShieldDashHandler.dash(player);

        tag.putBoolean(CHARGED_KEY, false);
        tag.putDouble(BLOCKED_INSTANCE_KEY, 0.0);
    }
}
