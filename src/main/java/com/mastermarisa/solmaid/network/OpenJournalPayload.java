package com.mastermarisa.solmaid.network;

import com.mastermarisa.solmaid.SOLMaid;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record OpenJournalPayload(
        List<String> recorded,
        int reached,
        List<Integer> milestones,
        int hpPerMilestone,
        int armorPerMilestone,
        int attackDamagePerMilestone,
        boolean enableBlacklist,
        List<String> blacklist,
        boolean enableWhitelist,
        List<String> whitelist
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenJournalPayload> TYPE =
            new CustomPacketPayload.Type<>(SOLMaid.resourceLocation("open_journal"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenJournalPayload> CODEC = StreamCodec.of(
            OpenJournalPayload::write,
            OpenJournalPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, OpenJournalPayload payload) {
        buf.writeCollection(payload.recorded(), FriendlyByteBuf::writeUtf);
        buf.writeVarInt(payload.reached());
        buf.writeCollection(payload.milestones(), FriendlyByteBuf::writeVarInt);
        buf.writeVarInt(payload.hpPerMilestone());
        buf.writeVarInt(payload.armorPerMilestone());
        buf.writeVarInt(payload.attackDamagePerMilestone());
        buf.writeBoolean(payload.enableBlacklist());
        buf.writeCollection(payload.blacklist(), FriendlyByteBuf::writeUtf);
        buf.writeBoolean(payload.enableWhitelist());
        buf.writeCollection(payload.whitelist(), FriendlyByteBuf::writeUtf);
    }

    private static OpenJournalPayload read(RegistryFriendlyByteBuf buf) {
        List<String> recorded = buf.readCollection(ArrayList::new, FriendlyByteBuf::readUtf);
        int reached = buf.readVarInt();
        List<Integer> milestones = buf.readCollection(ArrayList::new, FriendlyByteBuf::readVarInt);
        int hp = buf.readVarInt();
        int armor = buf.readVarInt();
        int attack = buf.readVarInt();
        boolean enableBlacklist = buf.readBoolean();
        List<String> blacklist = buf.readCollection(ArrayList::new, FriendlyByteBuf::readUtf);
        boolean enableWhitelist = buf.readBoolean();
        List<String> whitelist = buf.readCollection(ArrayList::new, FriendlyByteBuf::readUtf);
        return new OpenJournalPayload(recorded, reached, milestones, hp, armor, attack,
                enableBlacklist, blacklist, enableWhitelist, whitelist);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
