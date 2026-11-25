package com.mastermarisa.solmaid.event;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.entity.FoodRecord;
import com.mastermarisa.solmaid.init.InitTaskDataKeys;
import com.mastermarisa.solmaid.utils.EncodeUtils;
import com.mastermarisa.solmaid.utils.FilterHelper;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SOLMaid.MOD_ID)
public class OnMaidFoodEaten {
    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide()) return;

        if (event.getEntity() instanceof EntityMaid maid) {
            if (!FilterHelper.filter(event.getItem())) return;
            FoodRecord record = FoodRecord.getOrCreate(maid);
            if (record.add(EncodeUtils.encode(event.getItem()).toString(), maid))
                maid.setAndSyncData(InitTaskDataKeys.FOOD_RECORD, record);
        }
    }
}
