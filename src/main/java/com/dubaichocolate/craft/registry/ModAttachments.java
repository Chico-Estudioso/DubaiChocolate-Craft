package com.dubaichocolate.craft.registry;

import com.dubaichocolate.craft.DubaiChocolateMod;
import com.dubaichocolate.craft.expedition.ExpeditionProgress;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DubaiChocolateMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ExpeditionProgress>> EXPEDITION_PROGRESS =
            ATTACHMENT_TYPES.register("expedition_progress",
                    () -> AttachmentType.serializable(ExpeditionProgress::new).build());

    public static void register(IEventBus bus) {
        ATTACHMENT_TYPES.register(bus);
    }

    private ModAttachments() {
    }
}
