package com.mastermarisa.solmaid.logic;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.config.Settings;
import com.mastermarisa.solmaid.core.FoodJournal;
import com.mastermarisa.solmaid.core.MilestoneTable;
import com.mastermarisa.solmaid.core.Rewards;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class RewardApplier {
    private static final String HEALTH_NAME = "solmaid:health_boost";
    private static final String ARMOR_NAME = "solmaid:armor_boost";
    private static final String ATTACK_DAMAGE_NAME = "solmaid:attack_damage_boost";

    public static final UUID HEALTH_ID = modifierId(HEALTH_NAME);
    public static final UUID ARMOR_ID = modifierId(ARMOR_NAME);
    public static final UUID ATTACK_DAMAGE_ID = modifierId(ATTACK_DAMAGE_NAME);

    private RewardApplier() {
    }

    private static UUID modifierId(String name) {
        return UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
    }

    public static void applyDerived(EntityMaid maid) {
        if (!Settings.ready()) {
            return;
        }
        FoodJournal journal = JournalService.of(maid);
        Rewards rewards = Settings.rewards().accumulated(journal.reached());

        apply(maid, Attributes.MAX_HEALTH, HEALTH_ID, HEALTH_NAME, rewards.hp());
        apply(maid, Attributes.ARMOR, ARMOR_ID, ARMOR_NAME, rewards.armor());
        apply(maid, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_ID, ATTACK_DAMAGE_NAME, rewards.attackDamage());

        if (maid.getHealth() > maid.getMaxHealth()) {
            maid.setHealth(maid.getMaxHealth());
        }
    }

    public static int grantOneTime(EntityMaid maid) {
        if (!Settings.ready()) {
            return 0;
        }
        FoodJournal journal = JournalService.of(maid);
        int reached = journal.reached();
        List<Integer> newly = new ArrayList<>();
        for (int i = 0; i <= reached; i++) {
            if (!journal.isGranted(i)) {
                newly.add(i);
            }
        }
        if (newly.isEmpty()) {
            return 0;
        }
        newly.forEach(journal::markGranted);

        Rewards rewards = Settings.rewards();
        int favorability = rewards.favorability() * newly.size();
        if (favorability > 0) {
            maid.getFavorabilityManager().add(favorability);
        }
        notifyOwner(maid, newly.size(), reached);
        JournalService.save(maid);
        return newly.size();
    }

    private static void apply(EntityMaid maid, Attribute attribute, UUID id, String name, double amount) {
        AttributeInstance instance = maid.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        if (amount != 0.0) {
            instance.addPermanentModifier(new AttributeModifier(id, name, amount, AttributeModifier.Operation.ADDITION));
        }
    }

    private static void notifyOwner(EntityMaid maid, int count, int reached) {
        if (!Settings.milestoneMessage() || !(maid.getOwner() instanceof ServerPlayer player)) {
            return;
        }
        MilestoneTable table = Settings.table();
        Rewards rewards = Settings.rewards();

        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("message.solmaid.milestones_achieved", count).withStyle(ChatFormatting.AQUA));
        if (rewards.hp() > 0) {
            lines.add(Component.literal("+").append(Component.translatable("message.solmaid.hearts", rewards.hp()))
                    .withStyle(ChatFormatting.AQUA));
        }
        if (rewards.armor() > 0) {
            lines.add(Component.literal("+").append(Component.translatable("message.solmaid.armor", rewards.armor()))
                    .withStyle(ChatFormatting.AQUA));
        }
        if (rewards.attackDamage() > 0) {
            lines.add(Component.literal("+").append(
                    Component.translatable("message.solmaid.attack_damage", rewards.attackDamage()))
                    .withStyle(ChatFormatting.AQUA));
        }
        if (rewards.favorability() > 0) {
            lines.add(Component.translatable("message.solmaid.favorability_increased",
                    rewards.favorability() * count).withStyle(ChatFormatting.AQUA));
        }
        if (table.isMaxed(reached)) {
            lines.add(Component.translatable("message.solmaid.finished").withStyle(ChatFormatting.AQUA));
        }

        MutableComponent merged = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                merged.append("\n");
            }
            merged.append(lines.get(i));
        }
        player.sendSystemMessage(merged);
    }
}
