package com.mastermarisa.solmaid.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class PageFlipButton extends Button {
    private final boolean forward;

    public PageFlipButton(int x, int y, boolean forward, OnPress onPress) {
        super(x, y, JournalSprites.PAGE_BUTTON_WIDTH, JournalSprites.PAGE_BUTTON_HEIGHT,
                CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
        this.forward = forward;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        JournalSprites.pageButton(graphics, getX(), getY(), this.forward, isHovered());
    }
}
