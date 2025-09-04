package com.shokkoh.network;

import com.mojang.logging.LogUtils;
import com.shokkoh.LogUtil;
import com.shokkoh.capabilities.LevelCapEvents;
import com.shokkoh.capabilities.LevelCapProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;
import org.slf4j.Logger;

import java.util.function.Supplier;

public class ClientPacketHandler {
	private static final Logger LOGGER = LogUtils.getLogger();

	@OnlyIn(Dist.CLIENT)
	public static void handleLevelCapSync(int playerId, CompoundTag nbt, Supplier<NetworkEvent.Context> ctx) {
		var clientLevel = Minecraft.getInstance().level;
		if (clientLevel == null) return;

		var entity = Minecraft.getInstance().level.getEntity(playerId);
		if (entity instanceof Player player) {
			LevelCapProvider.getCap(LevelCapEvents.INSTANCE, player).ifPresent(cap -> {
				cap.loadNBTData(nbt);
				player.refreshDimensions();
			});
		}
	}
}
