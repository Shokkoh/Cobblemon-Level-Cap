package com.shokkoh;

import com.mojang.logging.LogUtils;
import com.shokkoh.capabilities.LevelCapEvents;
import com.shokkoh.events.ForgeBusEvents;
import com.shokkoh.events.ModBusEvents;
import com.shokkoh.network.ModMessages;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Reference.MOD_ID)
public class CobbleCap {
	private static final Logger LOGGER = LogUtils.getLogger();

	public CobbleCap() {
		LOGGER.info("[CobbleCap] CobbleCap mod is initializing...");
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

		modEventBus.addListener(this::commonSetup);
		modEventBus.register(new ModBusEvents());

		MinecraftForge.EVENT_BUS.register(this);
		MinecraftForge.EVENT_BUS.register(new ForgeBusEvents());
		MinecraftForge.EVENT_BUS.register(new LevelCapEvents());
		LOGGER.info("[CobbleCap] CobbleCap mod has been initialized successfully!");
	}

	private void commonSetup(final FMLCommonSetupEvent e) {
		e.enqueueWork(ModMessages::register);
	}
}
