package com.mastermarisa.solmaid.compat.jade;

import com.github.tartaricacid.touhoulittlemaid.api.event.AddJadeInfoEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.solmaid.core.FoodJournal;
import com.mastermarisa.solmaid.core.FoodKey;
import com.mastermarisa.solmaid.logic.FoodFilter;
import com.mastermarisa.solmaid.logic.JournalService;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import snownee.jade.api.ITooltip;

@OnlyIn(Dist.CLIENT)
public final class AddJadeInfo {
    private AddJadeInfo() {
    }

    @SubscribeEvent
    public static void onAddJadeInfo(AddJadeInfoEvent event) {
        EntityMaid maid = event.getMaid();
        ITooltip tooltip = event.getTooltip();
        FoodJournal journal = JournalService.of(maid);
        tooltip.add(Component.translatable("tooltip.solmaid.jade.eaten_count", journal.count())
                .withStyle(ChatFormatting.AQUA));

        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || stack.getFoodProperties(player) == null) {
            return;
        }
        if (!FoodFilter.test(stack)) {
            String key = FoodFilter.rules().mode() == FoodFilter.Mode.WHITELIST
                    ? "tooltip.solmaid.jade.not_whitelisted"
                    : "tooltip.solmaid.jade.blacklisted";
            tooltip.add(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        String id = FoodKey.of(stack).id();
        boolean eaten = journal.hasEaten(id);
        tooltip.add(Component.translatable(eaten ? "tooltip.solmaid.jade.eaten" : "tooltip.solmaid.jade.not_eaten")
                .withStyle(eaten ? ChatFormatting.GRAY : ChatFormatting.AQUA));
    }
}
