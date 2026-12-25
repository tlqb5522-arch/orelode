package com.tranquoc.deeplode.mixin;

import java.util.List;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlacedFeature.class)
public interface PlacedFeatureAccessor {
	@Mutable
	@Accessor("placement")
	void deeplode$setPlacement(List<PlacementModifier> placement);
}
