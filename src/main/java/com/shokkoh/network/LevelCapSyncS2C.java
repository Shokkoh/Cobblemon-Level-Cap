package com.shokkoh.network;

import com.shokkoh.capabilities.LevelCapEvents;
import com.shokkoh.capabilities.LevelCapProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class LevelCapSyncS2C {
	private CompoundTag nbt;
	private int playerId;

	public LevelCapSyncS2C(Player player) {
		LevelCapProvider.getCap(LevelCapEvents.INSTANCE, player).ifPresent(cap -> nbt = cap.saveNBTData());
		playerId = player.getId();
	}

	public LevelCapSyncS2C(FriendlyByteBuf buf) {
		nbt = buf.readNbt();
		playerId = buf.readInt();
	}

	public void toBytes(FriendlyByteBuf buf) {
		buf.writeNbt(nbt);
		buf.writeInt(playerId);
	}

	public void handle(Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			DistExecutor.unsafeRunWhenOn(
					Dist.CLIENT, () -> () -> {
						ClientPacketHandler.handleLevelCapSync(playerId, nbt, ctx);
					}
			);
		});
		ctx.get().setPacketHandled(true);
	}
}
