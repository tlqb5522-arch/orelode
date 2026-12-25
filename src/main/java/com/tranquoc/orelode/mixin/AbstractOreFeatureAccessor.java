package com.tranquoc.orelode.mixin;

import net.minecraft.world.level.levelgen.feature.AbstractOreFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractOreFeature.class)
public interface AbstractOreFeatureAccessor {
	@Mutable
	@Accessor("size")
	void orelode$setSize(int size);

	@Mutable
	@Accessor("discardChanceOnAirExposure")
	void orelode$setDiscardChance(float chance);
}
