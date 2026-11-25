package com.mastermarisa.solmaid.entity;

import com.github.tartaricacid.touhoulittlemaid.api.entity.data.TaskDataKey;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.init.InitConfig;
import com.mastermarisa.solmaid.init.InitTaskDataKeys;
import com.mastermarisa.solmaid.utils.AttributeUtils;
import com.mastermarisa.solmaid.utils.EncodeUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.INBTSerializable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Collector;

public class FoodRecord implements INBTSerializable<CompoundTag> {
    private ConcurrentSkipListSet<String> recorded;
    public int reached;

    public FoodRecord() {
        recorded = new ConcurrentSkipListSet<String>();
        reached = -1;
    }

    public boolean add(String id, EntityMaid maid) {
        if (recorded.add(id)) {
            tryUpdateMilestone(maid);
            return true;
        }
        return false;
    }

    public int size() { return recorded.size(); }

    public void tryUpdateMilestone(EntityMaid maid) {
        List<? extends Integer> milestones = InitConfig.MILESTONES();
        if (reached >= milestones.size() - 1) return;
        if (recorded.size() >= milestones.get(reached + 1)) {
            reached++;
            AttributeUtils.updateAttributes(maid);
            maid.getFavorabilityManager().add(InitConfig.FAVORABILITY());
            sendMessages(maid);
        }
    }

    public void sendMessages(EntityMaid maid) {
        if (maid.getOwner() instanceof ServerPlayer player) {
            player.sendChatMessage(
                    new OutgoingChatMessage.Disguised(
                            Component.translatable("message.solmaid.milestone_achieved",
                                    Component.translatable("message.solmaid.hearts",InitConfig.HP())).withStyle(ChatFormatting.AQUA)
                    ),
                    false,
                    ChatType.bind(ChatType.CHAT, player)
            );

            if(InitConfig.ARMOR() != 0){
                player.sendChatMessage(
                        new OutgoingChatMessage.Disguised(
                                Component.literal("+").append(Component.translatable("message.solmaid.armor",InitConfig.ARMOR())).withStyle(ChatFormatting.AQUA)
                        ),
                        false,
                        ChatType.bind(ChatType.CHAT, player)
                );
            }

            if(InitConfig.ATTACK_DAMAGE() != 0){
                player.sendChatMessage(
                        new OutgoingChatMessage.Disguised(
                                Component.literal("+").append(Component.translatable("message.solmaid.attack_damage",InitConfig.ATTACK_DAMAGE())).withStyle(ChatFormatting.AQUA)
                        ),
                        false,
                        ChatType.bind(ChatType.CHAT, player)
                );
            }

            if (InitConfig.FAVORABILITY() != 0) {
                player.sendChatMessage(
                        new OutgoingChatMessage.Disguised(
                                Component.translatable("message.solmaid.favorability_increased",InitConfig.FAVORABILITY()).withStyle(ChatFormatting.AQUA)
                        ),
                        false,
                        ChatType.bind(ChatType.CHAT, player)
                );
            }

            if(reached == InitConfig.MILESTONES().size() - 1){
                player.sendChatMessage(new OutgoingChatMessage.Disguised(Component.translatable("message.solmaid.finished").withStyle(ChatFormatting.AQUA)),false, ChatType.bind(ChatType.CHAT, player));
            }
        }
    }

    public void resolveAvailability(EntityMaid maid) {
        recorded = recorded.stream().
                dropWhile(str -> EncodeUtils.decode(str) == null).
                collect(Collector.of(
                        ConcurrentSkipListSet::new,
                        ConcurrentSkipListSet::add,
                        (l,l1) -> {
                            ConcurrentSkipListSet<String> set = new ConcurrentSkipListSet<>(l);
                            set.addAll(l1);
                            return set;
                        }
                ));
        reached = resolveReached();
        AttributeUtils.updateAttributes(maid);
    }

    public int resolveReached() {
        List<? extends Integer> milestones = InitConfig.MILESTONES();
        int r = Integer.MIN_VALUE;
        for (int i = 0;i < milestones.size();i++)
            if (milestones.get(i) > recorded.size()) {
                r = i - 1;
                break;
            }
        if (r == Integer.MIN_VALUE) r = milestones.size() - 1;
        return r;
    }

    public boolean isFoodEaten(ItemStack itemStack) {
        return recorded.contains(EncodeUtils.encode(itemStack).toString());
    }

    public List<Item> toItems() {
        return recorded.stream().map(EncodeUtils::decode).filter(Objects::nonNull).toList();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        EncodeUtils.writeStringSet(tag, recorded, "recorded");
        tag.putInt("reached", reached);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        recorded = EncodeUtils.readStringSet(tag, "recorded");
        reached = tag.getInt("reached");
    }

    public static FoodRecord getOrCreate(EntityMaid maid) {
        FoodRecord foodRecord = maid.getData(InitTaskDataKeys.FOOD_RECORD);
        if (foodRecord == null) {
            foodRecord = new FoodRecord();
            maid.setData(InitTaskDataKeys.FOOD_RECORD, foodRecord);
        }
        return foodRecord;
    }

    public static class DATA_KEY implements TaskDataKey<FoodRecord> {
        private static final ResourceLocation KEY = SOLMaid.resourceLocation("food_record");

        @Override
        public ResourceLocation getKey() { return KEY; }

        @Override
        public CompoundTag writeSaveData(FoodRecord foodRecord) {
            return foodRecord.serializeNBT();
        }

        @Override
        public FoodRecord readSaveData(CompoundTag compoundTag) {
            FoodRecord foodRecord = new FoodRecord();
            foodRecord.deserializeNBT(compoundTag);
            return foodRecord;
        }
    }
}
