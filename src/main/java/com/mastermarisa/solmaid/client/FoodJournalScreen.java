package com.mastermarisa.solmaid.client;

import com.mastermarisa.solmaid.core.MilestoneTable;
import com.mastermarisa.solmaid.core.Rewards;
import com.mastermarisa.solmaid.logic.FoodFilter;
import com.mastermarisa.solmaid.network.OpenJournalPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
public final class FoodJournalScreen extends Screen {
    private static final int ITEMS_PER_ROW = 6;
    private static final int ROWS_PER_PAGE = 7;
    private static final int ITEMS_PER_PAGE = ITEMS_PER_ROW * ROWS_PER_PAGE;
    private static final int ITEM_SIZE = 16;
    private static final int ROW_SPACING_X = 3;

    private static final int ROW_STRIDE = ITEM_SIZE + ROW_SPACING_X;

    private static final int TITLE_LEFT_OFFSET = 19;
    private static final int ROW_LEFT_OFFSET = 53;
    private static final int GRID_LEFT_OFFSET = 55;
    private static final int LINE_LEFT_OFFSET = 54;

    private final OpenJournalPayload data;
    private final MilestoneTable table;
    private final List<ItemStack> eaten = new ArrayList<>();
    private final List<ItemStack> untried = new ArrayList<>();
    private final List<Page> pages = new ArrayList<>();

    private int index;
    private int bookLeft;
    private int bookTop;
    private PageFlipButton previousButton;
    private PageFlipButton nextButton;
    private ItemStack hovered = ItemStack.EMPTY;

    private record Page(Component title, @Nullable List<ItemStack> items) {
    }

    public static void open(OpenJournalPayload data) {
        Minecraft.getInstance().setScreen(new FoodJournalScreen(data));
    }

    public FoodJournalScreen(OpenJournalPayload data) {
        super(Component.translatable("gui.solmaid.title.total_view"));
        this.data = data;
        FoodFilter.Rules rules = FoodFilter.Rules.parse(data.enableWhitelist(), data.enableBlacklist(),
                data.blacklist(), data.whitelist(), message -> {});
        this.table = MilestoneTable.of(data.milestones(), Rewards.NONE);

        Set<ResourceLocation> eatenIds = new HashSet<>();
        for (String id : data.recorded()) {
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location == null) {
                continue;
            }
            Item item = BuiltInRegistries.ITEM.get(location);
            if (item == Items.AIR) {
                continue;
            }
            this.eaten.add(new ItemStack(item));
            eatenIds.add(location);
        }
        for (ItemStack stack : edibleUnder(rules)) {
            if (!eatenIds.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                this.untried.add(stack);
            }
        }

        buildPages();
    }

    private static List<ItemStack> edibleUnder(FoodFilter.Rules rules) {
        List<ItemStack> result = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            ItemStack stack = new ItemStack(item);
            boolean edible;
            try {
                edible = stack.getFoodProperties(null) != null;
            } catch (RuntimeException e) {
                continue;
            }
            if (!edible) {
                continue;
            }
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (!rules.accepts(id, tag -> stack.is(TagKey.create(Registries.ITEM, tag)))) {
                continue;
            }
            result.add(stack);
        }
        result.sort(Comparator.comparing(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()));
        return result;
    }

    private void buildPages() {
        this.pages.add(new Page(Component.translatable("gui.solmaid.title.total_view"), null));
        addItemPages("gui.solmaid.title.tasted_food", this.eaten);
        addItemPages("gui.solmaid.title.untried_food", this.untried);
    }

    private void addItemPages(String titleKey, List<ItemStack> items) {
        Component title = Component.translatable(titleKey);
        if (items.isEmpty()) {
            this.pages.add(new Page(title, List.of()));
            return;
        }
        for (int from = 0; from < items.size(); from += ITEMS_PER_PAGE) {
            int to = Math.min(items.size(), from + ITEMS_PER_PAGE);
            this.pages.add(new Page(title, List.copyOf(items.subList(from, to))));
        }
    }

    @Override
    protected void init() {
        this.bookLeft = (this.width - JournalSprites.BOOK_WIDTH) / 2;
        this.bookTop = (this.height - JournalSprites.BOOK_HEIGHT) / 2;

        int buttonY = this.bookTop + JournalSprites.BOOK_HEIGHT - 23;
        this.previousButton = this.addRenderableWidget(new PageFlipButton(
                this.bookLeft + 20, buttonY, false, button -> turnPage(-1)));
        this.nextButton = this.addRenderableWidget(new PageFlipButton(
                this.bookLeft + JournalSprites.BOOK_WIDTH - 37, buttonY, true, button -> turnPage(1)));
        updateButtons();
    }

    private void turnPage(int delta) {
        int target = this.index + delta;
        if (target < 0 || target >= this.pages.size()) {
            return;
        }
        this.index = target;
        updateButtons();
    }

    private void updateButtons() {
        if (this.previousButton != null) {
            this.previousButton.visible = this.index > 0;
            this.nextButton.visible = this.index < this.pages.size() - 1;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY > 0.0) {
            turnPage(-1);
        } else if (scrollY < 0.0) {
            turnPage(1);
        }
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);

        renderBook(graphics, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        if (!this.hovered.isEmpty()) {
            List<Component> lines = null;
            if (this.minecraft != null) {
                lines = this.hovered.getTooltipLines(
                        Item.TooltipContext.of(this.minecraft.level),
                        this.minecraft.player,
                        this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
            }
            if (lines != null) {
                graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY, this.hovered);
            }
        }
    }

    private void renderBook(GuiGraphics graphics, int mouseX, int mouseY) {
        Page page = this.pages.get(this.index);
        JournalSprites.book(graphics, this.bookLeft, this.bookTop);

        Font font = this.font;
        int centerX = this.bookLeft + JournalSprites.BOOK_WIDTH / 2;

        graphics.drawString(font, page.title(), this.bookLeft + TITLE_LEFT_OFFSET, this.bookTop + 13,
                JournalSprites.TEXT_COLOR, false);
        int lineTop = this.bookTop + 24;
        graphics.fill(centerX - LINE_LEFT_OFFSET, lineTop,
                centerX + LINE_LEFT_OFFSET + 1, lineTop + 1, JournalSprites.LINE_COLOR);

        this.hovered = ItemStack.EMPTY;
        if (page.items() == null) {
            renderOverview(graphics, centerX);
        } else {
            renderItems(graphics, centerX, page.items(), mouseX, mouseY);
        }

        String pageNumber = String.valueOf(this.index + 1);
        graphics.drawString(font, pageNumber,
                centerX - font.width(pageNumber) / 2, this.bookTop + JournalSprites.BOOK_HEIGHT - 21,
                JournalSprites.TEXT_COLOR, false);
    }

    private void renderOverview(GuiGraphics graphics, int centerX) {
        int levels = Math.max(0, this.data.reached() + 1);
        int total = this.eaten.size() + this.untried.size();

        int y = this.bookTop + 28;
        y = drawStat(graphics, centerX, y, JournalSprites::hungerIcon,
                "gui.solmaid.total_view.food_eaten", this.eaten.size() + "/" + total);
        y = drawStat(graphics, centerX, y, JournalSprites::heartIcon,
                "gui.solmaid.total_view.hp_gained",
                this.data.hpPerMilestone() * levels + "/" + this.table.size() * this.data.hpPerMilestone());
        y = drawStat(graphics, centerX, y, JournalSprites::armorIcon,
                "gui.solmaid.total_view.armor_gained",
                this.data.armorPerMilestone() * levels + "/" + this.table.size() * this.data.armorPerMilestone());
        y = drawStat(graphics, centerX, y, JournalSprites::attackIcon,
                "gui.solmaid.total_view.attack_damage_gained",
                this.data.attackDamagePerMilestone() * levels + "/"
                        + this.table.size() * this.data.attackDamagePerMilestone());
    }

    private interface IconRenderer {
        void draw(GuiGraphics graphics, int x, int y);
    }

    private int drawStat(GuiGraphics graphics, int centerX, int y, IconRenderer icon,
                         String labelKey, String value) {
        int rowLeft = centerX - ROW_LEFT_OFFSET;
        icon.draw(graphics, rowLeft, y);
        graphics.drawString(this.font, Component.translatable(labelKey), rowLeft + 18, y + 1,
                JournalSprites.TEXT_COLOR, false);
        y += 12;
        graphics.drawString(this.font, value, centerX - this.font.width(value) / 2, y + 1,
                JournalSprites.TEXT_COLOR, false);
        y += 12;
        graphics.fill(centerX - LINE_LEFT_OFFSET, y, centerX + LINE_LEFT_OFFSET + 1, y + 1,
                JournalSprites.LINE_COLOR);
        return y + 4;
    }

    private void renderItems(GuiGraphics graphics, int centerX, List<ItemStack> items,
                             int mouseX, int mouseY) {
        int startX = centerX - GRID_LEFT_OFFSET;

        int startY = this.bookTop + 26;

        for (int i = 0; i < items.size(); i++) {
            int x = startX + (i % ITEMS_PER_ROW) * ROW_STRIDE;
            int y = startY + (i / ITEMS_PER_ROW) * ROW_STRIDE;
            if (mouseX >= x && mouseX < x + ITEM_SIZE && mouseY >= y && mouseY < y + ITEM_SIZE) {
                this.hovered = items.get(i);
            }
            graphics.renderItem(items.get(i), x, y);
        }

        int rows = Math.max(1, (items.size() + ITEMS_PER_ROW - 1) / ITEMS_PER_ROW);
        for (int row = 1; row <= rows; row++) {
            int lineY = startY + row * ROW_STRIDE - 2;
            graphics.fill(centerX - LINE_LEFT_OFFSET, lineY, centerX + LINE_LEFT_OFFSET + 1, lineY + 1,
                    JournalSprites.LINE_COLOR);
        }
    }
}
