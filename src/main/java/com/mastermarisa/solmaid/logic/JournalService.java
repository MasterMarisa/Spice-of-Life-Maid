package com.mastermarisa.solmaid.logic;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.core.FoodJournal;
import com.mastermarisa.solmaid.core.FoodKey;
import com.mastermarisa.solmaid.registry.ModTaskDataKeys;
import net.minecraft.world.item.ItemStack;

public final class JournalService {
    private JournalService() {
    }

    public static FoodJournal of(EntityMaid maid) {
        FoodJournal journal = maid.getData(ModTaskDataKeys.FOOD_JOURNAL);
        if (journal == null) {
            journal = new FoodJournal();
            maid.setData(ModTaskDataKeys.FOOD_JOURNAL, journal);
        }
        return journal;
    }

    public static void save(EntityMaid maid) {
        maid.setAndSyncData(ModTaskDataKeys.FOOD_JOURNAL, of(maid));
    }

    public static boolean record(EntityMaid maid, ItemStack stack) {
        if (of(maid).record(FoodKey.of(stack).id())) {
            save(maid);
            return true;
        }
        return false;
    }
}
