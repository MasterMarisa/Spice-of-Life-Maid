package com.mastermarisa.solmaid.registry;

import com.github.tartaricacid.touhoulittlemaid.api.entity.data.TaskDataKey;
import com.github.tartaricacid.touhoulittlemaid.entity.data.TaskDataRegister;
import com.mastermarisa.solmaid.core.FoodJournal;
import com.mastermarisa.solmaid.persistence.FoodJournalDataKey;

public final class ModTaskDataKeys {
    public static final TaskDataKey<FoodJournal> FOOD_JOURNAL = new FoodJournalDataKey();

    private ModTaskDataKeys() {
    }

    public static void registerAll(TaskDataRegister register) {
        register.register(FOOD_JOURNAL);
    }
}
