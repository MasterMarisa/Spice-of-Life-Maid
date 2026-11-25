package com.mastermarisa.solmaid.compat.jade;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;

public class JadeCompat {
    public static final boolean LOADED = ModList.get().isLoaded("jade");

    public static void register() {
        if (LOADED) {
            MinecraftForge.EVENT_BUS.register(OnAddJadeInfo.class);
        }
    }
}
