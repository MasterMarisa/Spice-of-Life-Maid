package com.mastermarisa.solmaid;

import com.mastermarisa.solmaid.compat.jade.JadeCompat;
import com.mastermarisa.solmaid.config.ServerConfig;
import com.mastermarisa.solmaid.config.Settings;
import com.mastermarisa.solmaid.network.NetworkHandler;
import com.mastermarisa.solmaid.registry.ModAttachments;
import com.mastermarisa.solmaid.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(SOLMaid.MOD_ID)
public class SOLMaid {
    public static final String MOD_ID = "solmaid";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SOLMaid(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        Settings.register(modBus);
        ModAttachments.register(modBus);
        ModItems.register(modBus);
        NetworkHandler.register(modBus);
        JadeCompat.register();
    }

    public static ResourceLocation resourceLocation(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
