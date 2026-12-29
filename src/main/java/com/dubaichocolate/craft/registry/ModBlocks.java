package com.dubaichocolate.craft.registry;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.block.CampTableBlock;
import com.dubaichocolate.craft.block.ExpeditionCoreBlock;
import com.dubaichocolate.craft.block.SealDoorBlock;
import com.dubaichocolate.craft.block.WaveSpawnerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(DubaiChocolateMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DubaiChocolateMod.MOD_ID);

    public static final DeferredBlock<WaveSpawnerBlock> WAVE_SPAWNER = BLOCKS.register("wave_spawner",
            () -> new WaveSpawnerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.5F, 9.0F)
                    .sound(SoundType.STONE)));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> WAVE_SPAWNER_ITEM =
            ITEMS.registerSimpleBlockItem("wave_spawner", WAVE_SPAWNER);

    public static final DeferredBlock<ExpeditionCoreBlock> EXPEDITION_CORE = BLOCKS.register("expedition_core",
            () -> new ExpeditionCoreBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(-1.0F, 3600000.0F)
                    .sound(SoundType.STONE)));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> EXPEDITION_CORE_ITEM =
            ITEMS.registerSimpleBlockItem("expedition_core", EXPEDITION_CORE);

    public static final DeferredBlock<SealDoorBlock> SEAL_DOOR = BLOCKS.register("seal_door",
            () -> new SealDoorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(SealDoorBlock.OPEN) ? 8 : 0)
                    .noOcclusion()));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> SEAL_DOOR_ITEM =
            ITEMS.registerSimpleBlockItem("seal_door", SEAL_DOOR);

    public static final DeferredBlock<CampTableBlock> CAMP_TABLE = BLOCKS.register("camp_table",
            () -> new CampTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.WOOD)));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> CAMP_TABLE_ITEM =
            ITEMS.registerSimpleBlockItem("camp_table", CAMP_TABLE);

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    private ModBlocks() {
    }
}
