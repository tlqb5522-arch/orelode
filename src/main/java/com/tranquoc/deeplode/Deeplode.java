package com.tranquoc.deeplode;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Deeplode: nhiều quặng hơn (tổng lượng), gom thành mạch to hơn (cỡ mạch), hai thứ chỉnh riêng.
// Chỉ chỉnh số liệu sinh quặng một lần lúc mở thế giới; lúc chơi không chạy gì thêm.
// Chỉ vùng đất mới tạo mới có quặng mới.
public class Deeplode implements ModInitializer {
	public static final String MOD_ID = "deeplode";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "repeat"), RepeatPlacement.CODEC);
		// Trước khi tạo các chiều không gian: dữ liệu và thẻ đã nạp xong, chưa chunk nào được sinh.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			DeeplodeConfig.load();
			OreTuner.apply(server.registryAccess());
		});
	}
}
