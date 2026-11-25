package com.mastermarisa.solmaid.compat;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.compat.solcarrot.SolCarrotBridge;
import com.mastermarisa.solmaid.config.ServerConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

public final class SolCarrotCompat {
    private SolCarrotCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded("solcarrot");
    }

    public static void mergeIfEnabled(EntityMaid maid, ServerPlayer owner) {
        if (!ServerConfig.solcarrotSync() || !isLoaded()) {
            return;
        }
        SolCarrotBridge.merge(maid, owner);
    }
}
