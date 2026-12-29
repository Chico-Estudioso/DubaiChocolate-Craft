package com.dubaichocolate.craft.network;

import com.dubaichocolate.craft.DubaiChocolateMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Datos que el servidor envía al cliente para dibujar el Cuaderno de
 * Expedición. Solo lleva lo necesario: id, nombre, nivel y estado por familia.
 */
public record ExpeditionBookPayload(List<Entry> entries) implements CustomPacketPayload {
    public record Entry(String id, String displayName, int tier, boolean discovered, boolean seal, int completions) {
    }

    public static final CustomPacketPayload.Type<ExpeditionBookPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    DubaiChocolateMod.MOD_ID, "expedition_book"));

    public static final StreamCodec<RegistryFriendlyByteBuf, Entry> ENTRY_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Entry::id,
            ByteBufCodecs.STRING_UTF8, Entry::displayName,
            ByteBufCodecs.VAR_INT, Entry::tier,
            ByteBufCodecs.BOOL, Entry::discovered,
            ByteBufCodecs.BOOL, Entry::seal,
            ByteBufCodecs.VAR_INT, Entry::completions,
            Entry::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, ExpeditionBookPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.collection(ArrayList::new, ENTRY_CODEC),
            ExpeditionBookPayload::entries,
            ExpeditionBookPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
