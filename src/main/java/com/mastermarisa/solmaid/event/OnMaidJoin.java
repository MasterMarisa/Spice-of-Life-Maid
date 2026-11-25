package com.mastermarisa.solmaid.event;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.entity.FoodRecord;
import com.mastermarisa.solmaid.init.InitTaskDataKeys;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SOLMaid.MOD_ID)
public class OnMaidJoin {
    @SubscribeEvent
    public static void onMaidJoinWorld(EntityJoinLevelEvent event){
        if (event.getLevel().isClientSide()) return;

        if(event.getEntity() instanceof EntityMaid maid){
            FoodRecord record = FoodRecord.getOrCreate(maid);
            record.resolveAvailability(maid);
            maid.setAndSyncData(InitTaskDataKeys.FOOD_RECORD, record);
        }
    }
}
