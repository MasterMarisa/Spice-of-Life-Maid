package com.mastermarisa.solmaid.core;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public record FoodKey(String id) {
    public static FoodKey of(Item item) {
        return new FoodKey(BuiltInRegistries.ITEM.getKey(item).toString());
    }

    public static FoodKey of(ItemStack stack) {
        return of(stack.getItem());
    }

    public static @Nullable FoodKey parse(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(raw);
        return id == null ? null : new FoodKey(id.toString());
    }

    public @Nullable Item resolve() {
        ResourceLocation location = ResourceLocation.tryParse(this.id);
        if (location == null) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.get(location);
        return item == Items.AIR ? null : item;
    }

    public boolean isResolvable() {
        return resolve() != null;
    }
}
