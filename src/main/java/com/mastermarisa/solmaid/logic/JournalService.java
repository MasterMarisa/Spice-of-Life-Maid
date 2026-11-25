package com.mastermarisa.solmaid.logic;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.core.FoodJournal;
import com.mastermarisa.solmaid.core.FoodKey;
import com.mastermarisa.solmaid.persistence.FoodJournalAttachment;
import net.minecraft.world.item.ItemStack;

public final class JournalService {
    private JournalService() {
    }

    public static FoodJournal of(EntityMaid maid) {
        return maid.getData(FoodJournalAttachment.TYPE);
    }

    public static void save(EntityMaid maid) {
        maid.setData(FoodJournalAttachment.TYPE, of(maid));
    }

    public static boolean record(EntityMaid maid, ItemStack stack) {
        if (of(maid).record(FoodKey.of(stack).id())) {
            save(maid);
            return true;
        }
        return false;
    }
}
