package com.mastermarisa.solmaid.persistence;

import com.mastermarisa.solmaid.core.FoodJournal;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class FoodJournalAttachment {
    private FoodJournalAttachment() {
    }

    public static final AttachmentType<FoodJournal> TYPE = AttachmentType
            .builder(FoodJournal::new)
            .serialize(new IAttachmentSerializer<CompoundTag, FoodJournal>() {
                @Override
                public FoodJournal read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                    return FoodJournal.fromTag(tag);
                }

                @Override
                public CompoundTag write(FoodJournal journal, HolderLookup.Provider provider) {
                    return journal.toTag();
                }
            })
            .sync(new Syncer())
            .build();

    static final class Syncer implements AttachmentSyncHandler<FoodJournal> {
        @Override
        public void write(RegistryFriendlyByteBuf buf, FoodJournal journal, boolean initialSync) {
            buf.writeCollection(journal.ids(), FriendlyByteBuf::writeUtf);
            buf.writeVarInt(journal.reached());
        }

        @Override
        public FoodJournal read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf,
                                @Nullable FoodJournal previous) {
            List<String> ids = buf.readCollection(ArrayList::new, FriendlyByteBuf::readUtf);
            int reached = buf.readVarInt();
            FoodJournal journal = new FoodJournal();
            for (String id : ids) {
                journal.record(id);
            }
            journal.setReached(reached);
            return journal;
        }
    }
}
