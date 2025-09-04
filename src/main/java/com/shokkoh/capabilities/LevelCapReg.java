package com.shokkoh.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class LevelCapReg {
	private final Player player;
	private int levelCap = 16; // Default level cap

	public LevelCapReg(Player player) {
		this.player = player;
	}

	public int getLevelCap() {
		return levelCap;
	}

	public void setLevelCap(int levelCap) {
		if (levelCap < 10) levelCap = 10;
		this.levelCap = levelCap;
	}

	public void addLevelCap(int amount) {
		if (amount < 0) return;
		this.levelCap += amount;
	}

	public void removeLevelCap(int amount) {
		if (amount < 0) return;
		this.levelCap -= amount;
		if (this.levelCap < 10) this.levelCap = 10;
	}

	public CompoundTag saveNBTData() {
		CompoundTag nbt = new CompoundTag();

		nbt.putInt("levelCap", this.levelCap);

		return nbt;
	}

	public void loadNBTData(CompoundTag nbt) {
		levelCap = nbt.getInt("levelCap");
	}

}
