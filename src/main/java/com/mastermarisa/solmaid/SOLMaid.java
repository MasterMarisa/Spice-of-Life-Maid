package com.mastermarisa.solmaid;

import com.mastermarisa.solmaid.compat.jade.JadeCompat;
import com.mastermarisa.solmaid.config.ServerConfig;
import com.mastermarisa.solmaid.config.Settings;
import com.mastermarisa.solmaid.network.NetworkHandler;
import com.mastermarisa.solmaid.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SOLMaid.MOD_ID)
public class SOLMaid {
    public static final String MOD_ID = "solmaid";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SOLMaid() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        Settings.register(modBus);
        ModItems.register(modBus);
        NetworkHandler.register();
        JadeCompat.register();
    }

    public static ResourceLocation resourceLocation(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
