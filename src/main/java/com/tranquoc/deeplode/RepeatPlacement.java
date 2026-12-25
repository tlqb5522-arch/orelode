package com.tranquoc.deeplode;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.RepeatingPlacement;

// Mỗi mạch dự định đặt được lặp lại trung bình `factor` lần: 0,6 là giữ 60% số mạch, 2,5 là hai mạch và nửa số lần thêm mạch nữa.
// Nằm sau bước "bao nhiêu mạch" của bản gốc nên không cần biết bước đó ghi thế nào (số cố định, khoảng, hay "1 trên 9 chunk").
public record RepeatPlacement(float factor) implements RepeatingPlacement {
	public static final MapCodec<RepeatPlacement> CODEC = Codec.floatRange(0.0F, 4096.0F).fieldOf("factor")
			.xmap(RepeatPlacement::new, RepeatPlacement::factor);

	@Override
	public int count(RandomSource random, BlockPos origin) {
		int whole = (int) factor;
		return random.nextFloat() < factor - whole ? whole + 1 : whole;
	}

	@Override
	public MapCodec<RepeatPlacement> codec() {
		return CODEC;
	}
}
