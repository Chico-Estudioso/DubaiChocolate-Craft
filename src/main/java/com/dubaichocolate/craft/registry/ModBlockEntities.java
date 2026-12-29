package com.dubaichocolate.craft.registry;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.blockentity.ExpeditionCoreBlockEntity;
import com.dubaichocolate.craft.blockentity.WaveSpawnerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DubaiChocolateMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaveSpawnerBlockEntity>> WAVE_SPAWNER =
            BLOCK_ENTITIES.register("wave_spawner",
                    () -> BlockEntityType.Builder.of(WaveSpawnerBlockEntity::new, ModBlocks.WAVE_SPAWNER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExpeditionCoreBlockEntity>> EXPEDITION_CORE =
            BLOCK_ENTITIES.register("expedition_core",
                    () -> BlockEntityType.Builder.of(ExpeditionCoreBlockEntity::new, ModBlocks.EXPEDITION_CORE.get()).build(null));

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }

    private ModBlockEntities() {
    }
}
