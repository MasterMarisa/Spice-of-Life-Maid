package com.mastermarisa.solmaid.network;

import com.mastermarisa.solmaid.client.FoodJournalScreen;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientJournalRouter {
    private ClientJournalRouter() {
    }

    public static void handle(OpenJournalPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> FoodJournalScreen.open(payload));
    }
}
