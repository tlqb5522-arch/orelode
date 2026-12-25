package com.tranquoc.deeplode;

import com.tranquoc.deeplode.mixin.AbstractOreFeatureAccessor;
import com.tranquoc.deeplode.mixin.PlacedFeatureAccessor;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.AbstractOreFeature;
import net.minecraft.world.level.levelgen.feature.ScatteredOreFeature;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import org.jspecify.annotations.Nullable;

// Chỉnh thẳng dữ liệu sinh quặng đã nạp (của game, của mod khác, của gói dữ liệu) thay vì đè file, nên quặng nào cũng ăn:
//   cỡ mạch mới = cỡ gốc × veinSize; số mạch mới = số gốc × amount × (khối mỗi mạch gốc / khối mỗi mạch mới).
// Mạch quặng khổng lồ có sẵn của game (Đồng + Đá hoa cương, Sắt + Tuff) sinh bằng cách khác, giữ nguyên.
public final class OreTuner {
	private static final List<String> KNOWN = List.of("ancient_debris", "coal", "iron", "copper", "gold", "redstone", "lapis",
			"diamond", "emerald", "quartz");

	private OreTuner() {}

	private record Done(double volumeRatio) {}

	public static void apply(RegistryAccess registries) {
		DeeplodeConfig config = DeeplodeConfig.get();
		Map<AbstractOreFeature, Done> done = new IdentityHashMap<>(); // một kiểu mạch có thể dùng cho nhiều tầng
		Map<String, Integer> summary = new TreeMap<>();
		for (PlacedFeature placed : registries.lookupOrThrow(Registries.PLACED_FEATURE)) {
			if (placed.placement().stream().anyMatch(RepeatPlacement.class::isInstance)) {
				continue; // đã chỉnh (hoặc gói dữ liệu tự dùng deeplode:repeat)
			}
			// Quặng trong hang băng gồm hai phần: vỏ đá rồi tới quặng bên trong. Vỏ đá phải to theo.
			List<AbstractOreFeature> parts = placed.getFeatures().map(h -> h.value())
					.filter(AbstractOreFeature.class::isInstance).map(AbstractOreFeature.class::cast).distinct().toList();
			AbstractOreFeature main = parts.stream().filter(f -> oreOf(f) != null).findFirst().orElse(null);
			if (main == null) {
				continue;
			}
			String ore = oreOf(main);
			if (config.skip.contains(blockId(main)) || config.skip.contains(ore)) {
				continue;
			}
			for (AbstractOreFeature part : parts) {
				done.computeIfAbsent(part, f -> resize(f, config.veinSize(ore), oreOf(f) != null ? config.hideFromCaves(ore) : 1.0));
			}
			double factor = config.amount(ore) * done.get(main).volumeRatio();
			if (Math.abs(factor - 1.0) > 0.001) {
				((PlacedFeatureAccessor) (Object) placed).deeplode$setPlacement(withRepeat(placed.placement(), (float) factor));
			}
			summary.merge(ore, 1, Integer::sum);
		}
		Deeplode.LOGGER.info("Tuned ore generation (x{} amount, x{} vein size): {}", config.amount, config.veinSize, summary);
	}

	private static Done resize(AbstractOreFeature feature, double scale, double hide) {
		int old = feature.size();
		int size = old <= 0 ? old : Math.max(1, Math.min(64, (int) Math.round(old * scale)));
		boolean scattered = feature instanceof ScatteredOreFeature;
		AbstractOreFeatureAccessor access = (AbstractOreFeatureAccessor) feature;
		if (size != old) {
			access.deeplode$setSize(size);
		}
		if (hide < 1.0) {
			access.deeplode$setDiscardChance((float) (feature.discardChanceOnAirExposure() * hide));
		}
		double after = VeinVolume.of(size, scattered);
		return new Done(after <= 0.0 ? 1.0 : VeinVolume.of(old, scattered) / after);
	}

	// Ngay trước bước rải mạch ra khắp chunk (sau bước đếm số mạch).
	private static List<PlacementModifier> withRepeat(List<PlacementModifier> old, float factor) {
		int at = 0;
		for (int i = 0; i < old.size(); i++) {
			if (old.get(i) instanceof InSquarePlacement || old.get(i) instanceof HeightRangePlacement) {
				at = i;
				break;
			}
		}
		List<PlacementModifier> list = new ArrayList<>(old);
		list.add(at, new RepeatPlacement(factor));
		return List.copyOf(list);
	}

	private static @Nullable BlockState oreState(AbstractOreFeature feature) {
		for (var target : feature.targetStates()) {
			BlockState state = target.state();
			if (state.is(ConventionalBlockTags.ORES) || state.is(Blocks.ANCIENT_DEBRIS)) {
				return state;
			}
		}
		return null;
	}

	private static String blockId(AbstractOreFeature feature) {
		BlockState state = oreState(feature);
		return state == null ? "" : BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
	}

	// Loại quặng để tra cấu hình; null nếu không phải quặng (đất, sỏi, đá hoa cương...).
	public static @Nullable String oreOf(AbstractOreFeature feature) {
		BlockState state = oreState(feature);
		if (state == null) {
			return null;
		}
		Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		if (id.getNamespace().equals("minecraft")) {
			for (String known : KNOWN) {
				if (id.getPath().contains(known)) {
					return known;
				}
			}
		}
		return id.toString();
	}
}
