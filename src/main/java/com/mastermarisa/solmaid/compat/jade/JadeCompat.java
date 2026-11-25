package com.mastermarisa.solmaid.compat.jade;

import com.mastermarisa.solmaid.SOLMaid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

public final class JadeCompat {
    private JadeCompat() {
    }

    public static void register() {
        if (FMLEnvironment.dist != Dist.CLIENT || !ModList.get().isLoaded("jade")) {
            return;
        }
        NeoForge.EVENT_BUS.register(AddJadeInfo.class);
        SOLMaid.LOGGER.debug("Jade integration enabled.");
    }
}
