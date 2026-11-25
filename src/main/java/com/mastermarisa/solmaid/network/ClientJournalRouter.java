package com.mastermarisa.solmaid.network;

import com.mastermarisa.solmaid.client.FoodJournalScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientJournalRouter {
    private ClientJournalRouter() {
    }

    public static void handle(OpenJournalPacket payload) {
        FoodJournalScreen.open(payload);
    }
}
