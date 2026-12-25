package com.tranquoc.orelode.test;

import com.tranquoc.orelode.RepeatPlacement;
import com.tranquoc.orelode.VeinVolume;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.AbstractOreFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class OrelodeGameTest {
	private static PlacedFeature placed(GameTestHelper helper, String id) {
		return helper.getLevel().registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).getValue(Identifier.withDefaultNamespace(id));
	}

	private static double repeat(PlacedFeature placed) {
		return placed.placement().stream().filter(RepeatPlacement.class::isInstance).mapToDouble(p -> ((RepeatPlacement) p).factor()).sum();
	}

	@GameTest
	public void defaultsDoubleTheOre(GameTestHelper helper) {
		PlacedFeature iron = placed(helper, "ore_iron_upper");
		AbstractOreFeature vein = (AbstractOreFeature) iron.feature().value();
		helper.assertTrue(vein.size() == 18, "Iron vein 9 -> 18, got " + vein.size());
		double total = repeat(iron) * VeinVolume.of(18, false) / VeinVolume.of(9, false);
		helper.assertTrue(Math.abs(total - 2.0) < 0.01, "Twice the iron, got " + total);
		AbstractOreFeature copper = (AbstractOreFeature) placed(helper, "ore_copper").feature().value();
		double copperTotal = repeat(placed(helper, "ore_copper")) * VeinVolume.of(copper.size(), false) / VeinVolume.of(copper.size() / 2, false);
		helper.assertTrue(Math.abs(copperTotal - 1.0) < 0.01, "As much copper as vanilla, got " + copperTotal);
		helper.assertTrue(repeat(placed(helper, "ore_dirt")) == 0.0, "Dirt is not an ore");
		AbstractOreFeature diamond = (AbstractOreFeature) placed(helper, "ore_diamond_buried").feature().value();
		helper.assertTrue(Math.abs(diamond.discardChanceOnAirExposure() - 0.6F) < 0.001F, "Buried diamonds show a little more");
		AbstractOreFeature debris = (AbstractOreFeature) placed(helper, "ore_ancient_debris_large").feature().value();
		helper.assertTrue(Math.abs(debris.discardChanceOnAirExposure() - 0.6F) < 0.001F, "Ancient Debris shows a little more");
		helper.succeed();
	}

	@GameTest
	public void repeatAveragesOut(GameTestHelper helper) {
		RandomSource random = RandomSource.create(1L);
		for (float factor : new float[] {0.0F, 0.6F, 2.5F}) {
			RepeatPlacement repeat = new RepeatPlacement(factor);
			int sum = 0;
			for (int i = 0; i < 20000; i++) {
				sum += repeat.count(random, BlockPos.ZERO);
			}
			helper.assertTrue(Math.abs(sum / 20000.0 - factor) < 0.03, factor + " gives " + sum / 20000.0);
		}
		helper.succeed();
	}
}
