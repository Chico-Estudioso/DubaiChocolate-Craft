package com.dubaichocolate.craft.client;

import com.dubaichocolate.craft.network.ExpeditionBookPayload;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPayloadHooks {
    public static void openExpeditionBook(List<ExpeditionBookPayload.Entry> entries) {
        Minecraft.getInstance().setScreen(new ExpeditionBookScreen(entries));
    }

    private ClientPayloadHooks() {
    }
}
