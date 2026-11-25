package com.mastermarisa.solmaid.compat.solcarrot;

import com.cazsius.solcarrot.SOLCarrotConfig;
import com.cazsius.solcarrot.api.SOLCarrotAPI;
import com.cazsius.solcarrot.tracking.FoodInstance;
import com.cazsius.solcarrot.tracking.FoodList;
import com.cazsius.solcarrot.tracking.MaxHealthHandler;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.config.Settings;
import com.mastermarisa.solmaid.core.FoodJournal;
import com.mastermarisa.solmaid.core.FoodKey;
import com.mastermarisa.solmaid.logic.FoodFilter;
import com.mastermarisa.solmaid.logic.JournalService;
import com.mastermarisa.solmaid.logic.RewardApplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class SolCarrotBridge {
    private static boolean failed;

    private SolCarrotBridge() {
    }

    public static void merge(EntityMaid maid, ServerPlayer owner) {
        if (failed) {
            return;
        }
        try {
            doMerge(maid, owner);
        } catch (Throwable throwable) {
            failed = true;
            SOLMaid.LOGGER.warn("Spice of Life: Carrot Edition sync failed, disabling it for this session.", throwable);
        }
    }

    private static void doMerge(EntityMaid maid, ServerPlayer owner) {
        FoodList theirs = FoodList.get(owner);
        FoodJournal ours = JournalService.of(maid);

        boolean pushed = false;
        for (String rawId : ours.ids()) {
            FoodKey key = FoodKey.parse(rawId);
            if (key == null) {
                continue;
            }
            Item item = key.resolve();

            if (item == null) {
                continue;
            }
            ItemStack stack = new ItemStack(item);
            if (stack.getFoodProperties(maid) == null) {
                continue;
            }
            if (!SOLCarrotConfig.shouldCount(stack)) {
                continue;
            }
            if (theirs.hasEaten(item)) {
                continue;
            }
            if (theirs.addFood(stack)) {
                pushed = true;
            }
        }
        if (pushed) {
            MaxHealthHandler.updateFoodHPModifier(owner);
            SOLCarrotAPI.syncFoodList(owner);
        }

        List<String> incoming = new ArrayList<>();
        for (FoodInstance instance : theirs.getEatenFoods()) {
            String encoded = instance.encode();
            if (encoded == null || !FoodFilter.test(encoded)) {
                continue;
            }
            incoming.add(encoded);
        }
        if (ours.merge(incoming) > 0) {
            ours.recomputeReached(Settings.table().counts());
            JournalService.save(maid);
            RewardApplier.applyDerived(maid);
            RewardApplier.grantOneTime(maid);
        }
    }

    public static int countOf(ServerPlayer owner) {
        return FoodList.get(owner).getEatenFoodCount();
    }

    public static boolean hasEaten(ServerPlayer owner, ResourceLocation id) {
        Item item = BuiltInRegistries.ITEM.get(id);
        return FoodList.get(owner).hasEaten(item);
    }
}
