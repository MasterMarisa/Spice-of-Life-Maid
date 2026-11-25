package com.mastermarisa.solmaid.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 1.20.1 的 Forge 网络包：NeoForge 的 {@code CustomPacketPayload} + {@code StreamCodec}
 * 在这里由手工编解码的 {@link FriendlyByteBuf} 版本取代，字段与顺序保持一致。
 */
public record OpenJournalPacket(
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
) {
    public OpenJournalPacket {
        recorded = List.copyOf(recorded);
        milestones = List.copyOf(milestones);
        blacklist = List.copyOf(blacklist);
        whitelist = List.copyOf(whitelist);
    }

    public static void encode(OpenJournalPacket payload, FriendlyByteBuf buf) {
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

    public static OpenJournalPacket decode(FriendlyByteBuf buf) {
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
        return new OpenJournalPacket(recorded, reached, milestones, hp, armor, attack,
                enableBlacklist, blacklist, enableWhitelist, whitelist);
    }

    public static void handle(OpenJournalPacket payload, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientJournalRouter.handle(payload)));
        context.get().setPacketHandled(true);
    }
}
