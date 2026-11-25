package com.mastermarisa.solmaid.event;

import com.github.tartaricacid.touhoulittlemaid.api.task.meal.MaidMealType;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.compat.SolCarrotCompat;
import com.mastermarisa.solmaid.config.ServerConfig;
import com.mastermarisa.solmaid.config.Settings;
import com.mastermarisa.solmaid.core.FoodJournal;
import com.mastermarisa.solmaid.logic.FoodFilter;
import com.mastermarisa.solmaid.logic.JournalService;
import com.mastermarisa.solmaid.logic.RewardApplier;
import com.mastermarisa.solmaid.network.OpenJournalPayload;
import com.mastermarisa.solmaid.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

@EventBusSubscriber(modid = SOLMaid.MOD_ID)
public final class GameEvents {
    private GameEvents() {
    }

    @SubscribeEvent
    public static void onFinishedUsingItem(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof EntityMaid maid)) {
            return;
        }
        if (!Settings.ready()) {
            return;
        }
        ItemStack stack = event.getItem();

        if (stack.isEmpty() || stack.getFoodProperties(maid) == null) {
            return;
        }
        if (!FoodFilter.test(stack)) {
            return;
        }

        if (JournalService.record(maid, stack)) {
            JournalService.of(maid).recomputeReached(Settings.table().counts());
            JournalService.save(maid);
            RewardApplier.applyDerived(maid);
            RewardApplier.grantOneTime(maid);
        }

        healOnEat(maid, stack);

        if (maid.getOwner() instanceof ServerPlayer owner) {
            SolCarrotCompat.mergeIfEnabled(maid, owner);
        }
    }

    private static void healOnEat(EntityMaid maid, ItemStack stack) {
        if (!ServerConfig.healOnEat()) {
            return;
        }
        FoodProperties food = stack.getFoodProperties(maid);
        if (food == null) {
            return;
        }
        float heal = healAmount(food.nutrition(), food.saturation(),
                ServerConfig.healPerNutrition(), ServerConfig.healCap());
        if (heal > 0.0F && maid.getHealth() < maid.getMaxHealth()) {
            maid.heal(heal);
        }
    }

    private static float healAmount(int nutrition, float saturationModifier, double healPerNutrition, double healCap) {
        if (nutrition <= 0 || healPerNutrition <= 0.0 || healCap <= 0.0) {
            return 0.0F;
        }
        float saturation = nutrition * saturationModifier * 2.0F;
        float value = Math.max(nutrition, saturation * 0.5F);
        return (float) Math.min(value * healPerNutrition, healCap);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerFinishedUsingItem(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!Settings.ready() || !ServerConfig.solcarrotSync()) {
            return;
        }
        mergeIntoOwnedMaids(player);
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!Settings.ready() || !ServerConfig.solcarrotSync()) {
            return;
        }

        if (player.getServer() != null) {
            player.getServer().execute(() -> mergeIntoOwnedMaids(player));
        }
    }

    private static void mergeIntoOwnedMaids(ServerPlayer player) {
        if (!SolCarrotCompat.isLoaded()) {
            return;
        }
        for (Entity entity : player.serverLevel().getAllEntities()) {
            if (entity instanceof EntityMaid maid && maid.getOwner() == player) {
                SolCarrotCompat.mergeIfEnabled(maid, player);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !Settings.ready()) {
            return;
        }
        if (!(event.getEntity() instanceof EntityMaid maid)) {
            return;
        }
        migrate(maid);
        if (maid.getOwner() instanceof ServerPlayer owner) {
            SolCarrotCompat.mergeIfEnabled(maid, owner);
        }
    }

    private static void migrate(EntityMaid maid) {
        FoodJournal journal = JournalService.of(maid);
        int stored = journal.reached();
        int recomputed = journal.recomputeReached(Settings.table().counts());

        RewardApplier.applyDerived(maid);
        if (recomputed != stored) {
            JournalService.save(maid);
        }
        RewardApplier.grantOneTime(maid);
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getTarget() instanceof EntityMaid maid)) {
            return;
        }
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ItemStack stack = player.getItemInHand(event.getHand());

        if (stack.is(ModItems.FOOD_BOOK.get())) {
            openJournal(serverPlayer, maid);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }

        if (tryFeed(player, maid, stack)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static boolean tryFeed(Player player, EntityMaid maid, ItemStack stack) {
        if (stack.isEmpty() || maid.isUsingItem()) {
            return false;
        }
        if (stack.getFoodProperties(maid) == null) {
            return false;
        }
        if (!FoodFilter.test(stack)) {
            return false;
        }

        InteractionHand hand;
        if (maid.getMainHandItem().isEmpty()) {
            hand = InteractionHand.MAIN_HAND;
        } else if (maid.getOffhandItem().isEmpty()) {
            hand = InteractionHand.OFF_HAND;
        } else {
            return false;
        }

        ItemStack food = player.hasInfiniteMaterials() ? stack.copyWithCount(1) : stack.split(1);
        if (food.isEmpty()) {
            return false;
        }
        maid.setItemInHand(hand, food);
        maid.getMaidBauble().fireEvent((bauble, s) -> {
            bauble.onMaidEat(maid, s, food, MaidMealType.HEAL_MEAL);
            return false;
        });
        maid.startUsingItem(hand);
        return true;
    }

    private static void openJournal(ServerPlayer player, EntityMaid maid) {
        if (!Settings.ready()) {
            return;
        }
        SolCarrotCompat.mergeIfEnabled(maid, player);

        FoodJournal journal = JournalService.of(maid);
        PacketDistributor.sendToPlayer(player, new OpenJournalPayload(
                journal.ids(),
                journal.reached(),
                List.copyOf(Settings.table().counts()),
                ServerConfig.hpPerMilestone(),
                ServerConfig.armorPerMilestone(),
                ServerConfig.attackDamagePerMilestone(),
                ServerConfig.enableBlacklist(),
                List.copyOf(ServerConfig.blacklist()),
                ServerConfig.enableWhitelist(),
                List.copyOf(ServerConfig.whitelist())));
    }
}
