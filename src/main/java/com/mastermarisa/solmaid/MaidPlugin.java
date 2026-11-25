package com.mastermarisa.solmaid;

import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.LittleMaidExtension;
import com.github.tartaricacid.touhoulittlemaid.entity.data.TaskDataRegister;
import com.mastermarisa.solmaid.registry.ModTaskDataKeys;

@LittleMaidExtension
public class MaidPlugin implements ILittleMaid {
    @Override
    public void registerTaskData(TaskDataRegister register) {
        ModTaskDataKeys.registerAll(register);
    }
}
