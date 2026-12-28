package com.dubaichocolate.craft;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(DubaiChocolateMod.MOD_ID)
public class DubaiChocolateMod {
    public static final String MOD_ID = "dubaichocolate_craft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DubaiChocolateMod(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("DubaiChocolate-Craft initialized");
    }
}
