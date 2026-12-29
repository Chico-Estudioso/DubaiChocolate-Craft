package com.dubaichocolate.craft.item;

import com.dubaichocolate.craft.expedition.ExpeditionDefinition;
import com.dubaichocolate.craft.expedition.ExpeditionDefinitions;
import com.dubaichocolate.craft.expedition.ExpeditionProgress;
import com.dubaichocolate.craft.network.ExpeditionBookPayload;
import com.dubaichocolate.craft.registry.ModAttachments;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Cuaderno de Expedición: al usarlo, el servidor envía al cliente el resumen
 * de familias y progreso, y el cliente abre la pantalla del cuaderno.
 */
public class ExpeditionBookItem extends Item {
    public ExpeditionBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer && !level.isClientSide) {
            PacketDistributor.sendToPlayer(serverPlayer, buildPayload(serverPlayer));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static ExpeditionBookPayload buildPayload(ServerPlayer player) {
        ExpeditionProgress progress = player.getData(ModAttachments.EXPEDITION_PROGRESS.get());
        List<ExpeditionBookPayload.Entry> entries = new ArrayList<>();
        for (ExpeditionDefinition definition : ExpeditionDefinitions.all().values()) {
            String id = definition.id();
            entries.add(new ExpeditionBookPayload.Entry(
                    id,
                    definition.displayName(),
                    definition.tier(),
                    progress.discovered().contains(id),
                    progress.hasSeal(id),
                    progress.completionsOf(id)));
        }
        entries.sort(Comparator.comparingInt(ExpeditionBookPayload.Entry::tier)
                .thenComparing(ExpeditionBookPayload.Entry::id));
        return new ExpeditionBookPayload(List.copyOf(entries));
    }
}
