package com.shokkoh.capabilities;

import com.shokkoh.CobbleCap;
import com.shokkoh.Reference;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LevelCapProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
	public static final ResourceLocation ID = new ResourceLocation(Reference.MOD_ID, "levelcap");
	private final Player player;
	private final LevelCapReg backend;
	private final LazyOptional<LevelCapReg> optional;

	public LevelCapProvider(Player player) {
		this.player = player;
		this.backend = new LevelCapReg(this.player);
		this.optional = LazyOptional.of(() -> backend);
	}

	@Override
	public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
		return LevelCapEvents.INSTANCE.orEmpty(cap, this.optional);
	}

	public static @NotNull <T> LazyOptional<T> getCap(Capability<T> cap, Entity entity) {
		return entity.getCapability(cap);
	}

	void invalidate() {
		this.optional.invalidate();
	}

	@Override
	public CompoundTag serializeNBT() {
		return this.backend.saveNBTData();
	}

	@Override
	public void deserializeNBT(CompoundTag nbt) {
		this.backend.loadNBTData(nbt);
	}
}
