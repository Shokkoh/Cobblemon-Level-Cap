package com.shokkoh.network;

import com.shokkoh.CobbleCap;
import com.shokkoh.Reference;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {
	public static SimpleChannel INSTANCE;
	private static int packetID = 0;

	private static int id() {
		return packetID++;
	}

	public static void register() {
		SimpleChannel net = NetworkRegistry.ChannelBuilder
				.named(new ResourceLocation(Reference.MOD_ID, "messagesold"))
				.networkProtocolVersion(() -> "1.0")
				.clientAcceptedVersions(s -> true)
				.serverAcceptedVersions(s -> true)
				.simpleChannel();

		INSTANCE = net;

		// Send data to client
		net.messageBuilder(LevelCapSyncS2C.class, id(), NetworkDirection.PLAY_TO_CLIENT)
				.decoder(LevelCapSyncS2C::new)
				.encoder(LevelCapSyncS2C::toBytes)
				.consumerMainThread(LevelCapSyncS2C::handle)
				.add();
	}

	//Manda un paquete al Servidor (message no es un mensaje, es un paquete)
	public static <MSG> void sendToServer(MSG message) {
		INSTANCE.sendToServer(message);
	}

	//Manda un paquete a un jugador (message no es un mensaje, es un paquete)
	public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
		INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
	}

	public static <MSG> void sendToClients(MSG message) {
		INSTANCE.send(PacketDistributor.ALL.noArg(), message);
	}

	public static <MSG> void sendToAll(Player player, MSG message) {
		INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), message);
	}
}
