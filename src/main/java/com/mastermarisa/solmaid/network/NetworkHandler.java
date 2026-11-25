package com.mastermarisa.solmaid.network;

import com.mastermarisa.solmaid.SOLMaid;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            SOLMaid.resourceLocation("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private NetworkHandler() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(OpenJournalPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenJournalPacket::encode)
                .decoder(OpenJournalPacket::decode)
                .consumerMainThread(OpenJournalPacket::handle)
                .add();
    }

    public static void sendToPlayer(ServerPlayer player, OpenJournalPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
