package com.dubaichocolate.craft.block;

import com.dubaichocolate.craft.blockentity.ExpeditionCoreBlockEntity;
import com.dubaichocolate.craft.expedition.DungeonInstance;
import com.dubaichocolate.craft.expedition.DungeonStates;
import com.dubaichocolate.craft.item.SealKeyItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Puerta de sello: bloque sólido que se abre con una Llave de Sello y se
 * vuelve a cerrar solo tras unos segundos si no hay nadie dentro. La llave no
 * se gasta.
 */
public class SealDoorBlock extends Block {
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    private static final int CLOSE_DELAY_TICKS = 100;
    private static final MapCodec<SealDoorBlock> CODEC = simpleCodec(SealDoorBlock::new);

    public SealDoorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(OPEN, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!(stack.getItem() instanceof SealKeyItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            boolean open = !state.getValue(OPEN);
            level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_ALL);
            level.playSound(null, pos, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE,
                    SoundSource.BLOCKS, 0.9F, 1.0F);
            if (open) {
                level.scheduleTick(pos, this, CLOSE_DELAY_TICKS);
                if (level instanceof ServerLevel serverLevel) {
                    markDoorOpened(serverLevel, pos);
                }
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void markDoorOpened(ServerLevel level, BlockPos pos) {
        ExpeditionCoreBlockEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (ExpeditionCoreBlockEntity core : ExpeditionCoreBlockEntity.findNear(level, pos, 2)) {
            double distance = core.getBlockPos().distSqr(pos);
            if (distance < best) {
                best = distance;
                nearest = core;
            }
        }
        if (nearest == null) {
            return;
        }
        DungeonStates states = DungeonStates.get(level);
        DungeonInstance instance = states.getOrCreate(nearest.getBlockPos().asLong(), nearest.getFamily());
        instance.setDoorsOpen(instance.doorsOpen() + 1);
        states.setDirty();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(OPEN)) {
            return;
        }
        boolean occupied = !level.getEntitiesOfClass(Player.class, new AABB(pos), player -> player.isAlive()).isEmpty();
        if (occupied) {
            level.scheduleTick(pos, this, 20);
            return;
        }
        level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7F, 1.1F);
    }
}
