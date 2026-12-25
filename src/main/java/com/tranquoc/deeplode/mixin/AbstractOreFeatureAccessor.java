package com.tranquoc.deeplode.mixin;

import net.minecraft.world.level.levelgen.feature.AbstractOreFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractOreFeature.class)
public interface AbstractOreFeatureAccessor {
	@Mutable
	@Accessor("size")
	void deeplode$setSize(int size);

	@Mutable
	@Accessor("discardChanceOnAirExposure")
	void deeplode$setDiscardChance(float chance);
}
