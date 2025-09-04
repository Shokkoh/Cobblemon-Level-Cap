package com.shokkoh;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.shokkoh.capabilities.LevelCapEvents;
import com.shokkoh.capabilities.LevelCapProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class LevelCapCommand {
	public LevelCapCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("cobblecap")
				.then(Commands.literal("get")
						.executes(context -> {
							ServerPlayer self = context.getSource().getPlayerOrException();
							return getLevelCap(self, context.getSource());
						})
						.then(Commands.argument("player", EntityArgument.player())
								.executes(context -> {
									ServerPlayer target = EntityArgument.getPlayer(context, "player");
									ServerPlayer sourcePlayer = context.getSource().getPlayerOrException();

									if (!target.getUUID().equals(sourcePlayer.getUUID()) && !context.getSource().hasPermission(2)) {
										context.getSource().sendFailure(Component.literal("You don't have permission to view others' level caps."));
										return 0;
									}

									return getLevelCap(target, context.getSource());
								})
						)
				)

				.then(Commands.literal("set")
						.requires(source -> source.hasPermission(2))
						.then(Commands.argument("player", EntityArgument.player())
								.then(Commands.argument("level", IntegerArgumentType.integer(10))
										.executes(context -> {
											ServerPlayer player = EntityArgument.getPlayer(context, "player");
											int level = IntegerArgumentType.getInteger(context, "level");
											return setLevelCap(player, level, context.getSource());
										})
								)
						)
				)

				.then(Commands.literal("add")
						.requires(source -> source.hasPermission(2))
						.then(Commands.argument("player", EntityArgument.player())
								.then(Commands.argument("amount", IntegerArgumentType.integer(1))
										.executes(context -> {
											ServerPlayer player = EntityArgument.getPlayer(context, "player");
											int amount = IntegerArgumentType.getInteger(context, "amount");
											return addLevelCap(player, amount, context.getSource());
										})
								)
						)
				)

				.then(Commands.literal("remove")
						.requires(source -> source.hasPermission(2))
						.then(Commands.argument("player", EntityArgument.player())
								.then(Commands.argument("amount", IntegerArgumentType.integer(1))
										.executes(context -> {
											ServerPlayer player = EntityArgument.getPlayer(context, "player");
											int amount = IntegerArgumentType.getInteger(context, "amount");
											return removeLevelCap(player, amount, context.getSource());
										})
								)
						)
				)
		);
	}

	private int getLevelCap(ServerPlayer player, CommandSourceStack source) {
		LevelCapProvider.getCap(LevelCapEvents.INSTANCE, player).ifPresent(cap -> {
			int current = cap.getLevelCap();
			if (player.getUUID().equals(source.getEntity().getUUID())) {
				source.sendSystemMessage(Component.translatable("cobblecap.level_cap.yours", current));
			} else {
				source.sendSystemMessage(Component.translatable("cobblecap.level_cap.get", player.getDisplayName(), current));
			}
		});
		return 1;
	}

	private static int setLevelCap(ServerPlayer player, int level, CommandSourceStack source) {
		LevelCapProvider.getCap(LevelCapEvents.INSTANCE, player).ifPresent(cap -> {
			int oldLevel = cap.getLevelCap();
			cap.setLevelCap(level);
			source.sendSystemMessage(Component.translatable("cobblecap.level_cap.updated", player.getDisplayName(), level, oldLevel));
		});
		return 1;
	}

	private static int addLevelCap(ServerPlayer player, int amount, CommandSourceStack source) {
		LevelCapProvider.getCap(LevelCapEvents.INSTANCE, player).ifPresent(cap -> {
			int oldLevel = cap.getLevelCap();
			cap.addLevelCap(amount);
			int newLevel = cap.getLevelCap();
			source.sendSystemMessage(Component.translatable("cobblecap.level_cap.updated", player.getDisplayName(), newLevel, oldLevel));
		});
		return 1;
	}

	private static int removeLevelCap(ServerPlayer player, int amount, CommandSourceStack source) {
		LevelCapProvider.getCap(LevelCapEvents.INSTANCE, player).ifPresent(cap -> {
			int oldLevel = cap.getLevelCap();
			cap.removeLevelCap(amount);
			int newLevel = cap.getLevelCap();
			source.sendSystemMessage(Component.translatable("cobblecap.level_cap.updated", player.getDisplayName(), newLevel, oldLevel));
		});
		return 1;
	}
}
