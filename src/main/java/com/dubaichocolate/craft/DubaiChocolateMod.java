package com.dubaichocolate.craft;

import com.dubaichocolate.craft.command.DccCommands;
import com.dubaichocolate.craft.config.DccConfig;
import com.dubaichocolate.craft.expedition.CampSafety;
import com.dubaichocolate.craft.expedition.DungeonWorldEvents;
import com.dubaichocolate.craft.expedition.ExpeditionReloadListener;
import com.dubaichocolate.craft.expedition.ExpeditionRewards;
import com.dubaichocolate.craft.network.ModPayloads;
import com.dubaichocolate.craft.registry.ModAttachments;
import com.dubaichocolate.craft.registry.ModBlockEntities;
import com.dubaichocolate.craft.registry.ModBlocks;
import com.dubaichocolate.craft.registry.ModEntities;
import com.dubaichocolate.craft.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(DubaiChocolateMod.MOD_ID)
public class DubaiChocolateMod {
    public static final String MOD_ID = "dubaichocolate_craft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DubaiChocolateMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, DccConfig.SPEC);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModAttachments.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(DccCommands::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(ExpeditionReloadListener::onAddReloadListener);
        NeoForge.EVENT_BUS.addListener(ExpeditionRewards::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(DungeonWorldEvents::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(CampSafety::onFinalizeSpawn);
        modEventBus.addListener(ModPayloads::onRegisterPayloads);
        LOGGER.info("DubaiChocolate-Craft initialized");
    }
}
