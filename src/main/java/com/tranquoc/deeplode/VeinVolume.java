package com.tranquoc.deeplode;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

// Một mạch cỡ `size` ra trung bình bao nhiêu khối quặng? Cỡ gấp đôi thì mạch to gấp 3–4 lần chứ không phải 2,
// nên phải tính thật (dựng thử theo đúng công thức của game) để giảm số mạch cho vừa, giữ tổng lượng quặng.
public final class VeinVolume {
	private static final int SAMPLES = 200;
	private static final int MAX_SIZE = 64;
	private static final double[] BLOB = new double[MAX_SIZE + 1];
	private static final double[] SCATTERED = new double[MAX_SIZE + 1];

	private VeinVolume() {}

	public static synchronized double of(int size, boolean scattered) {
		if (size <= 0) {
			return 0.0;
		}
		double[] cache = scattered ? SCATTERED : BLOB;
		int s = Math.min(size, MAX_SIZE);
		if (cache[s] == 0.0) {
			Random random = new Random(size * 31L);
			long total = 0;
			for (int i = 0; i < SAMPLES; i++) {
				total += scattered ? scattered(s, random) : blob(s, random);
			}
			cache[s] = Math.max(0.05, (double) total / SAMPLES);
		}
		return cache[s];
	}

	// OreFeature: chuỗi hình cầu dọc một đoạn thẳng.
	private static int blob(int size, Random random) {
		double dir = random.nextFloat() * Math.PI;
		double spread = size / 8.0;
		int radius = (int) Math.ceil((size / 16.0 * 2.0 + 1.0) / 2.0);
		int half = (int) Math.ceil(spread) + radius + 1;
		int width = 2 * half + 1;
		double x0 = Math.sin(dir) * spread;
		double z0 = Math.cos(dir) * spread;
		double y0 = random.nextInt(3) - 2;
		double y1 = random.nextInt(3) - 2;
		int[] min = new int[width * width];
		int[] max = new int[width * width];
		Arrays.fill(min, Integer.MAX_VALUE);
		Arrays.fill(max, Integer.MIN_VALUE);
		for (int i = 0; i < size; i++) {
			double step = (double) i / size;
			double cx = x0 - 2.0 * x0 * step;
			double cz = z0 - 2.0 * z0 * step;
			double cy = y0 + (y1 - y0) * step;
			double r = ((Math.sin(Math.PI * step) + 1.0) * random.nextDouble() * size / 16.0 + 1.0) / 2.0;
			for (int x = (int) Math.floor(cx - r); x <= Math.floor(cx + r); x++) {
				for (int z = (int) Math.floor(cz - r); z <= Math.floor(cz + r); z++) {
					double left = r * r - (x + 0.5 - cx) * (x + 0.5 - cx) - (z + 0.5 - cz) * (z + 0.5 - cz);
					if (left <= 0.0) {
						continue;
					}
					double span = Math.sqrt(left);
					int low = (int) Math.floor(cy - 0.5 - span) + 1;
					int high = (int) Math.ceil(cy - 0.5 + span) - 1;
					if (low <= high) {
						int index = (x + half) * width + z + half;
						min[index] = Math.min(min[index], low);
						max[index] = Math.max(max[index], high);
					}
				}
			}
		}
		int blocks = 0;
		for (int i = 0; i < min.length; i++) {
			if (min[i] <= max[i]) {
				blocks += max[i] - min[i] + 1;
			}
		}
		return blocks;
	}

	// ScatteredOreFeature (Mảnh vỡ cổ đại): vài khối rải quanh một điểm, có thể trùng ô.
	private static int scattered(int size, Random random) {
		Set<Long> cells = new HashSet<>();
		int tries = random.nextInt(size + 1);
		for (int i = 0; i < tries; i++) {
			int d = Math.min(i, 7);
			long key = 0;
			for (int axis = 0; axis < 3; axis++) {
				key = key * 32 + 16 + Math.round((random.nextFloat() - random.nextFloat()) * d);
			}
			cells.add(key);
		}
		return cells.size();
	}
}
