package com.mastermarisa.solmaid.init;

import com.github.tartaricacid.touhoulittlemaid.api.entity.data.TaskDataKey;
import com.github.tartaricacid.touhoulittlemaid.entity.data.TaskDataRegister;
import com.mastermarisa.solmaid.entity.FoodRecord;

public class InitTaskDataKeys {
    public static TaskDataKey<FoodRecord> FOOD_RECORD = new FoodRecord.DATA_KEY();

    public static void registerAll(TaskDataRegister register) {
        register.register(FOOD_RECORD);
    }
}
