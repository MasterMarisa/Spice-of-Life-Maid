package com.mastermarisa.solmaid.compat.jade;

import com.mastermarisa.solmaid.SOLMaid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;

public final class JadeCompat {
    private JadeCompat() {
    }

    public static void register() {
        if (FMLEnvironment.dist != Dist.CLIENT || !ModList.get().isLoaded("jade")) {
            return;
        }
        MinecraftForge.EVENT_BUS.register(AddJadeInfo.class);
        SOLMaid.LOGGER.debug("Jade integration enabled.");
    }
}
