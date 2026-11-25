package com.mastermarisa.solmaid;

import com.mastermarisa.solmaid.init.InitCompats;
import com.mastermarisa.solmaid.init.InitConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SOLMaid.MOD_ID)
public class SOLMaid {
    public static final String MOD_ID = "solmaid";

    public static ResourceLocation resourceLocation(String path) { return new ResourceLocation(MOD_ID, path); }

    public SOLMaid() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        InitConfig.register(ModLoadingContext.get());
        InitCompats.register();
    }
}
