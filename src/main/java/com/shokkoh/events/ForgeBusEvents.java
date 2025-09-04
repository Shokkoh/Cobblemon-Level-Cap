package com.shokkoh.events;

import com.mojang.logging.LogUtils;
import com.shokkoh.CobbleCap;
import com.shokkoh.LevelCapCommand;
import com.shokkoh.Reference;
import com.shokkoh.capabilities.LevelCapEvents;
import com.shokkoh.capabilities.LevelCapProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.command.ConfigCommand;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeBusEvents {
	private static final Logger LOGGER = LogUtils.getLogger();

	@SubscribeEvent
	public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent e) {
		Player player = e.getEntity();
		LevelCapProvider.getCap(LevelCapEvents.INSTANCE, player).ifPresent(cap -> {
			player.sendSystemMessage(Component.translatable("cobblecap.level_cap.yours", cap.getLevelCap()));
		});
	}

	@SubscribeEvent
	public void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> e) {
		if (e.getObject() instanceof Player player) {
			final LevelCapProvider provider = new LevelCapProvider(player);

			e.addCapability(LevelCapProvider.ID, provider);
		}
	}

	@SubscribeEvent
	public void onCommandsRegister(RegisterCommandsEvent e) {
		new LevelCapCommand(e.getDispatcher());

		ConfigCommand.register(e.getDispatcher());
		LOGGER.info("[CobbleCap] Commands registered successfully!");
	}
}
