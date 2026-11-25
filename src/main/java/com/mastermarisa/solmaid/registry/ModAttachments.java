package com.mastermarisa.solmaid.registry;

import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.core.FoodJournal;
import com.mastermarisa.solmaid.persistence.FoodJournalAttachment;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SOLMaid.MOD_ID);

    public static final Supplier<AttachmentType<FoodJournal>> FOOD_JOURNAL =
            ATTACHMENT_TYPES.register("food_record", () -> FoodJournalAttachment.TYPE);

    private ModAttachments() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENT_TYPES.register(modBus);
    }
}
