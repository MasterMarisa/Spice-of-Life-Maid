package com.mastermarisa.solmaid.utils;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.entity.FoodRecord;
import com.mastermarisa.solmaid.init.InitConfig;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

public class AttributeUtils {
    public static final UUID HEALTH_MODIFIER = UUID.nameUUIDFromBytes("solmaid:health_boost".getBytes());
    public static final UUID ARMOR_MODIFIER = UUID.nameUUIDFromBytes("solmaid:armor_boost".getBytes());
    public static final UUID ATTACK_DAMAGE_MODIFIER = UUID.nameUUIDFromBytes("solmaid:attack_damage_boost".getBytes());

    public static void updateModifier(EntityMaid maid, Attribute type, AttributeModifier modifier) {
        AttributeInstance attribute = getAttribute(maid, type);
        attribute.removeModifier(modifier);
        attribute.addPermanentModifier(modifier);
    }

    public static @Nullable AttributeModifier getModifier(EntityMaid maid, Attribute type, UUID uuid) {
        return getAttribute(maid, type).getModifier(uuid);
    }

    public static AttributeInstance getAttribute(EntityMaid maid, Attribute type) {
        return Objects.requireNonNull(maid.getAttribute(type));
    }

    public static void updateAttributes(EntityMaid maid) {
        updateHP(maid);
        updateArmor(maid);
        updateAttackDamage(maid);
    }

    private static void updateHP(EntityMaid maid) {
        FoodRecord foodRecord = FoodRecord.getOrCreate(maid);
        double total = (foodRecord.reached + 1) * InitConfig.HP();
        if (!maid.level().isClientSide) {
            AttributeModifier modifier = new AttributeModifier(HEALTH_MODIFIER, "solmaid:health_boost", total, AttributeModifier.Operation.ADDITION);
            updateModifier(maid, Attributes.MAX_HEALTH, modifier);
        }
    }

    private static void updateArmor(EntityMaid maid) {
        FoodRecord foodRecord = FoodRecord.getOrCreate(maid);
        double total = (foodRecord.reached + 1) * InitConfig.ARMOR();
        if (!maid.level().isClientSide) {
            AttributeModifier modifier = new AttributeModifier(ARMOR_MODIFIER, "solmaid:armor_boost", total, AttributeModifier.Operation.ADDITION);
            updateModifier(maid, Attributes.ARMOR, modifier);
        }
    }

    private static void updateAttackDamage(EntityMaid maid) {
        FoodRecord foodRecord = FoodRecord.getOrCreate(maid);
        double total = (foodRecord.reached + 1) * InitConfig.ATTACK_DAMAGE();
        if (!maid.level().isClientSide) {
            AttributeModifier modifier = new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "solmaid:attack_damage_boost", total, AttributeModifier.Operation.ADDITION);
            updateModifier(maid, Attributes.ATTACK_DAMAGE, modifier);
        }
    }
}
