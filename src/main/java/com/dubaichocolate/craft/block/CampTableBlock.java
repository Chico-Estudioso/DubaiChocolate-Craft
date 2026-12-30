package com.dubaichocolate.craft.block;

import com.dubaichocolate.craft.expedition.CampTrades;
import com.dubaichocolate.craft.expedition.RelicCatalog;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Mesa de Planos del Campamento de Expedición. Al usarla muestra en el chat
 * las compras de suministros y los planos desbloqueables con botones clicables.
 */
public class CampTableBlock extends Block {
    private static final MapCodec<CampTableBlock> CODEC = simpleCodec(CampTableBlock::new);
    private static final int LINK_COLOR = 0x66DD66;

    public CampTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer && !level.isClientSide) {
            sendMenu(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void sendMenu(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("camp.dubaichocolate_craft.menu.header"));
        for (CampTrades.Trade trade : CampTrades.TRADES) {
            Component resultName = CampTrades.resolveItem(trade.resultItem()) == null
                    ? Component.literal(trade.resultItem()) : CampTrades.resolveItem(trade.resultItem()).getDescription();
            Component costName = CampTrades.resolveItem(trade.costItem()) == null
                    ? Component.literal(trade.costItem()) : CampTrades.resolveItem(trade.costItem()).getDescription();
            MutableComponent line = Component.translatable("camp.dubaichocolate_craft.menu.trade",
                    trade.resultCount(), resultName, trade.costCount(), costName);
            line.append(" ").append(button(Component.translatable("camp.dubaichocolate_craft.menu.buy"),
                    "/dcc camp buy " + trade.id()));
            player.sendSystemMessage(line);
        }
        for (CampTrades.Blueprint blueprint : CampTrades.BLUEPRINTS) {
            Component materialName = CampTrades.resolveItem(blueprint.materialItem()) == null
                    ? Component.literal(blueprint.materialItem()) : CampTrades.resolveItem(blueprint.materialItem()).getDescription();
            MutableComponent line = Component.translatable("camp.dubaichocolate_craft.menu.blueprint",
                    Component.translatable(blueprint.displayName()), blueprint.materialCount(), materialName);
            line.append(" ").append(button(Component.translatable("camp.dubaichocolate_craft.menu.unlock"),
                    "/dcc camp unlock " + blueprint.id()));
            player.sendSystemMessage(line);
        }
        for (RelicCatalog.Relic relic : RelicCatalog.ALL) {
            Component relicName = CampTrades.resolveItem(relic.resultItem()) == null
                    ? Component.literal(relic.resultItem())
                    : CampTrades.resolveItem(relic.resultItem()).getDescription();
            List<Component> costs = new ArrayList<>();
            for (RelicCatalog.Cost cost : relic.costs()) {
                Component costName = CampTrades.resolveItem(cost.itemId()) == null
                        ? Component.literal(cost.itemId()) : CampTrades.resolveItem(cost.itemId()).getDescription();
                costs.add(Component.translatable("camp.dubaichocolate_craft.menu.cost", cost.count(), costName));
            }
            MutableComponent ingredients = Component.literal("");
            for (int i = 0; i < costs.size(); i++) {
                if (i > 0) {
                    ingredients.append(", ");
                }
                ingredients.append(costs.get(i));
            }
            MutableComponent line = Component.translatable("camp.dubaichocolate_craft.menu.craft",
                    relicName, ingredients);
            line.append(" ").append(button(Component.translatable("camp.dubaichocolate_craft.menu.craft_button"),
                    "/dcc camp craft " + relic.id()));
            player.sendSystemMessage(line);
        }
    }

    private static Component button(Component label, String command) {
        return label.copy().withStyle(style -> style
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withColor(LINK_COLOR));
    }
}
