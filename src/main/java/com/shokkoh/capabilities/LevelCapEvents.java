package com.shokkoh.capabilities;

import com.mojang.logging.LogUtils;
import com.shokkoh.CobbleCap;
import com.shokkoh.Reference;
import com.shokkoh.network.LevelCapSyncS2C;
import com.shokkoh.network.ModMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public class LevelCapEvents {
	private static final Logger LOGGER = LogUtils.getLogger();
	public static final Capability<LevelCapReg> INSTANCE = CapabilityManager.get(new CapabilityToken<>() {});

	public static void syncLevelCap(Player player) {
		ModMessages.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new LevelCapSyncS2C(player));
	}

	@SubscribeEvent
	public void onPlayerJoinWorld(PlayerEvent.PlayerLoggedInEvent e) {
		syncLevelCap(e.getEntity());
		e.getEntity().refreshDimensions();
		LevelCapProvider.getCap(INSTANCE, e.getEntity()).ifPresent(cap -> {
			if (cap.getLevelCap() < 10) {
				cap.setLevelCap(10);
				syncLevelCap(e.getEntity());
			}
		});
	}

	@SubscribeEvent
	public void playerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
		syncLevelCap(e.getEntity());
	}

	@SubscribeEvent
	public void playerRespawn(PlayerEvent.PlayerRespawnEvent e) {
		syncLevelCap(e.getEntity());
	}

	@SubscribeEvent
	public void onRegisterCapabilities(RegisterCapabilitiesEvent e) {
		e.register(LevelCapReg.class);
	}

	@SubscribeEvent
	public void onPlayerCloned(PlayerEvent.Clone e) {
		var player = e.getEntity();
		var original = e.getOriginal();

		original.reviveCaps();

		LevelCapProvider.getCap(INSTANCE, player).ifPresent(
				cap -> LevelCapProvider.getCap(INSTANCE, original).ifPresent(originalcap ->
						cap.loadNBTData(originalcap.saveNBTData())));


		original.invalidateCaps();
	}

	@SubscribeEvent
	public static void onTrackingStart(PlayerEvent.StartTracking e) {
		var trackingplayer = e.getEntity();
		if (!(trackingplayer instanceof ServerPlayer serverPlayer)) return;

		var tracked = e.getTarget();
		if (tracked instanceof ServerPlayer trackedPlayer) {
			LevelCapProvider.getCap(INSTANCE, tracked).ifPresent(cap -> {
				ModMessages.sendToPlayer(new LevelCapSyncS2C(trackedPlayer), serverPlayer);
			});
		}
	}
}
