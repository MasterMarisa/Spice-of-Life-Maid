package com.mastermarisa.solmaid.persistence;

import com.github.tartaricacid.touhoulittlemaid.api.entity.data.TaskDataKey;
import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.core.FoodJournal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.20.1 没有 NeoForge 的 data attachment，这里用女仆自己的 TaskDataKey 承载同一份
 * {@link FoodJournal}：写盘数据沿用 {@code recorded} / {@code reached} / {@code granted} 三个键，
 * 因此 1.0.x 的旧存档可以直接被读出来。
 */
public final class FoodJournalDataKey implements TaskDataKey<FoodJournal> {
    private static final ResourceLocation KEY = SOLMaid.resourceLocation("food_record");

    @Override
    public ResourceLocation getKey() {
        return KEY;
    }

    @Override
    public CompoundTag writeSaveData(FoodJournal journal) {
        return journal.toTag();
    }

    @Override
    public FoodJournal readSaveData(CompoundTag tag) {
        return FoodJournal.fromTag(tag);
    }
}
