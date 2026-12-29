package com.dubaichocolate.craft.network;

import com.dubaichocolate.craft.client.ClientPayloadHooks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ModPayloads {
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
                ExpeditionBookPayload.TYPE,
                ExpeditionBookPayload.STREAM_CODEC,
                ModPayloads::onExpeditionBook);
    }

    private static void onExpeditionBook(ExpeditionBookPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                ClientPayloadHooks.openExpeditionBook(payload.entries());
            }
        });
    }

    private ModPayloads() {
    }
}
