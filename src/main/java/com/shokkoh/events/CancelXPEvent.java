package com.shokkoh.events;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.ExperienceGainedPreEvent;
import com.shokkoh.capabilities.LevelCapEvents;
import com.shokkoh.capabilities.LevelCapProvider;
import kotlin.Unit;
import net.minecraft.network.chat.Component;

public class CancelXPEvent {

	public static Unit onExperienceGained(ExperienceGainedPreEvent e) {
		var owner = e.getPokemon().getOwnerPlayer();
		if (owner != null && !owner.isCreative()) {
			LevelCapProvider.getCap(LevelCapEvents.INSTANCE, owner).ifPresent(cap -> {
				int levelCap = cap.getLevelCap();
				int maxExp = e.getPokemon().getExperienceToLevel(levelCap);
				String pokeName = e.getPokemon().getDisplayName().getString();

				if (e.getPokemon().getLevel() >= levelCap) {
					e.setExperience(0);
					owner.sendSystemMessage(Component.translatable("cobblecap.level_cap.reached", pokeName, levelCap), true);
				} else {
					e.setExperience(Math.min(e.getExperience(), maxExp));
				}
			});
		}
		return Unit.INSTANCE;
	}
}
