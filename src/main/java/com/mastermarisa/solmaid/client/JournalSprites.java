package com.mastermarisa.solmaid.client;

import com.mastermarisa.solmaid.SOLMaid;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class JournalSprites {
    public static final ResourceLocation BOOK = SOLMaid.resourceLocation("textures/gui/food_book.png");
    public static final ResourceLocation ICONS = SOLMaid.resourceLocation("textures/gui/icons.png");
    public static final ResourceLocation VANILLA_ARMOR =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/sprites/hud/armor_full.png");

    public static final int BOOK_WIDTH = 147;
    public static final int BOOK_HEIGHT = 182;
    public static final int PAGE_BUTTON_WIDTH = 17;
    public static final int PAGE_BUTTON_HEIGHT = 10;

    public static final int TEXT_COLOR = 0x80000000;

    public static final int LINE_COLOR = 0x40000000;

    private JournalSprites() {
    }

    public static void book(GuiGraphics graphics, int x, int y) {
        graphics.blit(BOOK, x, y, 1, 1, BOOK_WIDTH, BOOK_HEIGHT, 400, 256);
    }

    public static void hungerIcon(GuiGraphics graphics, int x, int y) {
        graphics.blit(BOOK, x, y, 19, 227, 9, 9, 400, 256);
    }

    public static void heartIcon(GuiGraphics graphics, int x, int y) {
        graphics.blit(BOOK, x, y, 3, 227, 9, 9, 400, 256);
    }

    public static void armorIcon(GuiGraphics graphics, int x, int y) {
        graphics.blit(VANILLA_ARMOR, x, y, 0, 0, 9, 9, 9, 9);
    }

    public static void attackIcon(GuiGraphics graphics, int x, int y) {
        graphics.blit(ICONS, x, y, 3, 3, 9, 9, 128, 64);
    }

    public static void pageButton(GuiGraphics graphics, int x, int y, boolean forward, boolean hovered) {
        int u = hovered ? 26 : 3;
        int v = forward ? 194 : 207;
        graphics.blit(BOOK, x, y, u, v, PAGE_BUTTON_WIDTH, PAGE_BUTTON_HEIGHT, 400, 256);
    }
}
