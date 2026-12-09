package com.resolve.resolve;

import com.mojang.logging.LogUtils;
import com.resolve.resolve.attribute.ModAttributes;
import com.resolve.resolve.command.ResolveCommand;
import com.resolve.resolve.config.ResolveConfig;
import com.resolve.resolve.network.ModNetworking;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ResolveMod.MOD_ID)
public class ResolveMod {
    public static final String MOD_ID = "resolve";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ResolveMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ResolveConfig.SPEC);

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModAttributes.ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetworking::register);
        LOGGER.info("Resolve mod common setup complete.");
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        ResolveCommand.register(event.getDispatcher());
    }
}
