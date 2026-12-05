package dev.itemlock.gui;

import dev.itemlock.ItemLockClient;
import dev.itemlock.Locks;
import dev.itemlock.core.LockStore;
import dev.itemlock.core.ScrollArea;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Links alle Items mit Suche, rechts die gesperrten Items. */
public final class ItemLockScreen extends Screen {
    private static final int CELL = 20;
    private static final int ROW = 20;
    private static final int PANEL = 0xF0181A20;
    private static final int INSET = 0xFF0E0F13;
    private static final int BORDER = 0xFF3A3E4A;
    private static final int CELL_BACK = 0xFF23262F;
    private static final int CELL_HOVER = 0xFF4A5062;
    private static final int CELL_LOCKED = 0xFF5C4A16;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREY = 0xFF9AA0AE;
    private static final int GOLD = 0xFFFFC93C;
    private static final int RED = 0xFFFF6B6B;

    private record Entry(String id, ItemStack stack, String name, String searchText) {
    }

    private final List<Entry> allEntries = new ArrayList<>();
    private final List<Entry> visible = new ArrayList<>();
    private final List<Entry> locked = new ArrayList<>();

    private String query = "";
    private int gridScroll;
    private int listScroll;
    private boolean confirmUnlockAll;
    private boolean saveFailed;

    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private ScrollArea grid;
    private ScrollArea list;
    private ButtonWidget unlockAllButton;

    public ItemLockScreen() {
        super(Text.translatable("itemlock.title"));
    }

    @Override
    protected void init() {
        if (allEntries.isEmpty()) {
            for (Item item : Registries.ITEM) {
                if (item == Items.AIR) {
                    continue;
                }
                ItemStack stack = new ItemStack(item);
                String id = Locks.id(item);
                String name = stack.getName().getString();
                allEntries.add(new Entry(id, stack, name, (name + " " + id).toLowerCase(Locale.ROOT)));
            }
        }

        panelWidth = Math.min(420, width - 10);
        panelHeight = Math.min(260, height - 10);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;

        int listWidth = Math.max(110, panelWidth * 36 / 100);
        int columns = Math.max(1, (panelWidth - listWidth - 24) / CELL);
        int rows = Math.max(1, (panelHeight - 96) / CELL);
        grid = new ScrollArea(left + 8, top + 56, columns, rows, CELL, CELL);
        int listX = grid.x() + grid.width() + 10;
        list = new ScrollArea(listX, top + 56, 1, rows * CELL / ROW, left + panelWidth - 8 - listX, ROW);

        TextFieldWidget search = new TextFieldWidget(textRenderer, grid.x(), top + 22, grid.width(), 18,
                Text.translatable("itemlock.search"));
        search.setPlaceholder(Text.translatable("itemlock.search"));
        search.setMaxLength(64);
        search.setText(query);
        search.setChangedListener(text -> {
            query = text;
            gridScroll = 0;
            filter();
        });
        addDrawableChild(search);
        setInitialFocus(search);

        int buttonY = top + panelHeight - 28;
        int buttonWidth = (panelWidth - 24) / 3;
        addDrawableChild(ButtonWidget.builder(Text.translatable("itemlock.lock_hand"), button -> lockHeldItem())
                .dimensions(left + 8, buttonY, buttonWidth, 20).build());
        unlockAllButton = addDrawableChild(
                ButtonWidget.builder(Text.translatable("itemlock.unlock_all"), button -> unlockAll())
                        .dimensions(left + 12 + buttonWidth, buttonY, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("itemlock.done"), button -> close())
                .dimensions(left + 16 + buttonWidth * 2, buttonY, buttonWidth, 20).build());

        confirmUnlockAll = false;
        filter();
        refreshLocked();
    }

    private void filter() {
        String needle = query.trim().toLowerCase(Locale.ROOT);
        visible.clear();
        for (Entry entry : allEntries) {
            if (entry.searchText().contains(needle)) {
                visible.add(entry);
            }
        }
        gridScroll = grid.clamp(gridScroll, visible.size());
    }

    private void refreshLocked() {
        LockStore store = ItemLockClient.store();
        locked.clear();
        for (Entry entry : allEntries) {
            if (store.isLocked(entry.id())) {
                locked.add(entry);
            }
        }
        locked.sort(Comparator.comparing(Entry::name, String.CASE_INSENSITIVE_ORDER));
        listScroll = list.clamp(listScroll, locked.size());
        unlockAllButton.active = !store.lockedIds().isEmpty();
    }

    private void changed() {
        saveFailed = !ItemLockClient.save();
        confirmUnlockAll = false;
        unlockAllButton.setMessage(Text.translatable("itemlock.unlock_all"));
        refreshLocked();
    }

    private void lockHeldItem() {
        if (client == null || client.player == null) {
            return;
        }
        ItemStack held = client.player.getMainHandStack();
        if (!held.isEmpty()) {
            ItemLockClient.store().lock(Locks.id(held.getItem()));
            changed();
        }
    }

    /** Erst der zweite Klick löscht alles, damit nichts versehentlich entsperrt wird. */
    private void unlockAll() {
        if (!confirmUnlockAll) {
            confirmUnlockAll = true;
            unlockAllButton.setMessage(Text.translatable("itemlock.confirm"));
            return;
        }
        ItemLockClient.store().unlockAll();
        changed();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int index = grid.indexAt(click.x(), click.y(), gridScroll, visible.size());
            if (index >= 0) {
                ItemLockClient.store().toggle(visible.get(index).id());
                changed();
                return true;
            }
            index = list.indexAt(click.x(), click.y(), listScroll, locked.size());
            if (index >= 0 && click.x() >= list.x() + list.width() - 18) {
                ItemLockClient.store().toggle(locked.get(index).id());
                changed();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int step = (int) -Math.signum(verticalAmount);
        if (grid.contains(mouseX, mouseY)) {
            gridScroll = grid.clamp(gridScroll + step, visible.size());
            return true;
        }
        if (list.contains(mouseX, mouseY)) {
            listScroll = list.clamp(listScroll + step, locked.size());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, width, height, 0xB0000000);
        context.fill(left - 1, top - 1, left + panelWidth + 1, top + panelHeight + 1, BORDER);
        context.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        context.fill(grid.x() - 1, grid.y() - 1, grid.x() + grid.width() + 1, grid.y() + grid.height() + 1, INSET);
        context.fill(list.x() - 1, list.y() - 1, list.x() + list.width() + 1, list.y() + list.height() + 1, INSET);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);

        LockIcon.draw(context, left + 8, top + 8);
        context.drawTextWithShadow(textRenderer, title, left + 19, top + 8, GOLD);
        context.drawTextWithShadow(textRenderer, Text.translatable("itemlock.all", visible.size()),
                grid.x(), top + 45, GREY);
        context.drawTextWithShadow(textRenderer, Text.translatable("itemlock.locked", locked.size()),
                list.x(), top + 45, GOLD);

        Entry hovered = renderGrid(context, mouseX, mouseY);
        renderList(context, mouseX, mouseY);

        Text footer = Text.translatable(saveFailed ? "itemlock.save_failed" : "itemlock.hint");
        context.drawTextWithShadow(textRenderer, footer, left + 8, top + panelHeight - 39,
                saveFailed ? RED : GREY);

        if (hovered != null) {
            context.drawTooltip(textRenderer,
                    List.of(Text.literal(hovered.name()), Text.literal(hovered.id())), mouseX, mouseY);
        }
    }

    private Entry renderGrid(DrawContext context, int mouseX, int mouseY) {
        if (visible.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.translatable("itemlock.no_results"),
                    grid.x() + 4, grid.y() + 4, GREY);
            return null;
        }
        int hoveredIndex = grid.indexAt(mouseX, mouseY, gridScroll, visible.size());
        int first = gridScroll * grid.columns();
        int last = Math.min(visible.size(), first + grid.columns() * grid.rows());
        for (int i = first; i < last; i++) {
            Entry entry = visible.get(i);
            int x = grid.x() + (i - first) % grid.columns() * CELL;
            int y = grid.y() + (i - first) / grid.columns() * CELL;
            boolean isLocked = ItemLockClient.store().isLocked(entry.id());
            int back = i == hoveredIndex ? CELL_HOVER : isLocked ? CELL_LOCKED : CELL_BACK;
            context.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, back);
            context.drawItem(entry.stack(), x + 2, y + 2);
            if (isLocked) {
                context.drawStackOverlay(textRenderer, entry.stack(), x + 2, y + 2);
            }
        }
        drawScrollbar(context, grid, gridScroll, visible.size());
        return hoveredIndex >= 0 ? visible.get(hoveredIndex) : null;
    }

    private void renderList(DrawContext context, int mouseX, int mouseY) {
        if (locked.isEmpty()) {
            context.enableScissor(list.x(), list.y(), list.x() + list.width(), list.y() + list.height());
            context.drawTextWithShadow(textRenderer, Text.translatable("itemlock.empty"),
                    list.x() + 4, list.y() + 6, GREY);
            context.disableScissor();
            return;
        }
        int hoveredIndex = list.indexAt(mouseX, mouseY, listScroll, locked.size());
        int last = Math.min(locked.size(), listScroll + list.rows());
        for (int i = listScroll; i < last; i++) {
            Entry entry = locked.get(i);
            int x = list.x();
            int y = list.y() + (i - listScroll) * ROW;
            int right = x + list.width();
            context.fill(x + 1, y + 1, right - 3, y + ROW - 1, i == hoveredIndex ? CELL_HOVER : CELL_BACK);
            context.drawItem(entry.stack(), x + 2, y + 2);
            context.drawStackOverlay(textRenderer, entry.stack(), x + 2, y + 2);
            context.enableScissor(x + 22, y, right - 19, y + ROW);
            context.drawTextWithShadow(textRenderer, entry.name(), x + 22, y + 6, WHITE);
            context.disableScissor();
            context.drawTextWithShadow(textRenderer, "✕", right - 13, y + 6, RED);
        }
        drawScrollbar(context, list, listScroll, locked.size());
    }

    private void drawScrollbar(DrawContext context, ScrollArea area, int scroll, int entries) {
        int max = area.maxScroll(entries);
        if (max == 0) {
            return;
        }
        int thumb = Math.max(8, area.height() * area.rows() / (area.rows() + max));
        int y = area.y() + (area.height() - thumb) * scroll / max;
        int x = area.x() + area.width() - 1;
        context.fill(x, y, x + 2, y + thumb, GREY);
    }

    @Override
    public void close() {
        ItemLockClient.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
