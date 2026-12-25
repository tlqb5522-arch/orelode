package com.tranquoc.orelode;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

// config/orelode.json — sửa xong vào lại thế giới (hoặc khởi động lại server) là có tác dụng với vùng đất mới.
public class OrelodeConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static OrelodeConfig instance = new OrelodeConfig();

	// Tổng lượng quặng so với bản gốc: 2 là gấp đôi, 4 là gấp bốn, 1 là như gốc.
	public double amount = 2.0;
	// Cỡ mạch so với bản gốc (game cho tối đa 64). Mạch to lên thì số mạch tự giảm, tổng lượng giữ đúng mức trên.
	public double veinSize = 2.0;
	// Chỉnh riêng từng loại: coal, iron, copper, gold, redstone, lapis, diamond, emerald, quartz, ancient_debris,
	// hoặc id khối quặng của mod khác (vd. "expandeddelight:salt_ore"). Mục nào không ghi thì theo mức chung.
	public Map<String, Ore> ores = new LinkedHashMap<>();
	// Id khối quặng không đụng tới.
	public List<String> skip = new ArrayList<>();
	// Phiên bản file cấu hình (mod tự ghi, đừng sửa).
	public int configVersion = 0;

	public static class Ore {
		public Double amount;
		public Double veinSize;
		// Khối quặng sát hang bị bỏ đi bao nhiêu so với bản gốc: 1 như gốc, 0 là không bỏ (lộ ra hết).
		// Bản gốc giấu Kim cương 50–100%, Mảnh vỡ cổ đại 100%.
		public Double hideFromCaves;

		public Ore() {
		}

		Ore(Double amount, Double veinSize, Double hideFromCaves) {
			this.amount = amount;
			this.veinSize = veinSize;
			this.hideFromCaves = hideFromCaves;
		}
	}

	public OrelodeConfig() {
		ores.put("coal", new Ore(null, 1.5, null));   // bản gốc đã to sẵn
		ores.put("copper", new Ore(1.0, null, null)); // bản gốc đã dễ tìm: tổng như gốc, chỉ gom thành mạch to
		ores.put("quartz", new Ore(null, 1.5, null));
		ores.put("diamond", new Ore(null, null, 0.6));
		ores.put("ancient_debris", new Ore(null, null, 0.6));
	}

	public static OrelodeConfig get() {
		return instance;
	}

	public double amount(String ore) {
		Ore o = ores.get(ore);
		return clamp(o != null && o.amount != null ? o.amount : amount, 0.0, 32.0);
	}

	public double veinSize(String ore) {
		Ore o = ores.get(ore);
		return clamp(o != null && o.veinSize != null ? o.veinSize : veinSize, 0.25, 16.0);
	}

	public double hideFromCaves(String ore) {
		Ore o = ores.get(ore);
		return o != null && o.hideFromCaves != null ? clamp(o.hideFromCaves, 0.0, 1.0) : 1.0;
	}

	private static double clamp(double v, double min, double max) {
		return Double.isNaN(v) ? 1.0 : Math.max(min, Math.min(max, v));
	}

	public static void load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("orelode.json");
		Path old = file.resolveSibling("deeplode.json"); // tên cũ của mod: giữ lại thiết lập đã chỉnh
		if (Files.exists(old) && !Files.exists(file)) {
			try {
				Files.move(old, file);
			} catch (IOException e) {
				Orelode.LOGGER.warn("Could not rename {}", old, e);
			}
		}
		OrelodeConfig next = new OrelodeConfig();
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file)) {
				OrelodeConfig read = GSON.fromJson(reader, OrelodeConfig.class);
				if (read != null) {
					next = read;
				}
			} catch (IOException | RuntimeException e) {
				Orelode.LOGGER.warn("Could not read {}, using defaults (file left untouched)", file, e);
				instance = next;
				return;
			}
		}
		if (next.ores == null) {
			next.ores = new LinkedHashMap<>();
		}
		if (next.skip == null) {
			next.skip = new ArrayList<>();
		}
		if (next.configVersion < 2) {
			next.ores.putIfAbsent("copper", new Ore(1.0, null, null)); // file cấu hình cũ chưa có mức riêng cho Đồng
			next.configVersion = 2;
		}
		instance = next;
		try (Writer writer = Files.newBufferedWriter(file)) {
			GSON.toJson(next, writer); // ghi lại để có đủ mục mới
		} catch (IOException e) {
			Orelode.LOGGER.warn("Could not write {}", file, e);
		}
	}
}
