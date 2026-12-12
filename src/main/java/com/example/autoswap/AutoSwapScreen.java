package com.example.autoswap;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class AutoSwapScreen extends Screen {
    private static final int CELL = 32;
    private static final int STEP = 36;
    private static final int PANEL_W = 620;
    private static final int PANEL_H = 390;

    private int left, top, inventoryX, inventoryY, offhandX, offhandY;
    private int pendingSlot = -1;
    private boolean waitingForKey;

    public AutoSwapScreen() {
        super(Text.literal("AutoSwap"));
    }

    @Override
    protected void init() {
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
        inventoryX = left + 24;
        inventoryY = top + 112;
        offhandX = left + 356;
        offhandY = top + 245;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Keep the 3D world visible and sharp behind the ClickGUI; do not draw the vanilla blur/dim overlay.

        // Main window and restrained violet accent, inspired by compact ClickGUI layouts.
        ctx.fill(left, top, left + PANEL_W, top + PANEL_H, 0x8C10141C);
        ctx.fill(left, top, left + PANEL_W, top + 1, 0xA06B8DCE);
        ctx.fill(left, top + PANEL_H - 1, left + PANEL_W, top + PANEL_H, 0x805B6578);
        ctx.fill(left, top, left + 1, top + PANEL_H, 0x805B6578);
        ctx.fill(left + PANEL_W - 1, top, left + PANEL_W, top + PANEL_H, 0x805B6578);
        ctx.fill(left, top, left + PANEL_W, top + 2, 0xFF6B7280);
        ctx.fill(left, top + 2, left + PANEL_W, top + 65, 0x60404B60);
        ctx.fill(left + 1, top + 64, left + PANEL_W - 1, top + 65, 0xFF55585F);

        ctx.drawText(textRenderer, Text.literal("Modules"), left + 20, top + 13, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, Text.literal("Configs"), left + 82, top + 13, 0xFFB8BBC2, false);
        ctx.drawText(textRenderer, Text.literal("Friends"), left + 145, top + 13, 0xFFB8BBC2, false);
        ctx.drawText(textRenderer, Text.literal("AutoSwap"), left + 208, top + 13, 0xFFB8BBC2, false);
        ctx.fill(left + 18, top + 31, left + 82, top + 33, 0xFF4D8DFF);
        ctx.fill(left + 184, top + 37, left + 436, top + 58, 0x80101216);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Search"), left + 310, top + 43, 0xFF8B8E96);
        ctx.drawText(textRenderer, Text.literal("AUTOSWAP"), left + 22, top + 76, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, Text.literal("INVENTORY SWAP MODULE"), left + 22, top + 90, 0xFF9A9DA5, false);

        String state = SwapConfig.enabled ? "ENABLED" : "DISABLED";
        int stateColor = SwapConfig.enabled ? 0xFF6FA4FF : 0xFFFF7777;
        ctx.fill(left + PANEL_W - 118, top + 75, left + PANEL_W - 22, top + 99,
                SwapConfig.enabled ? 0xFF203C35 : 0xFF40272D);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(state),
                left + PANEL_W - 70, top + 82, stateColor);

        // Inventory area.
        ctx.drawText(textRenderer, Text.literal("ИНВЕНТАРЬ"), inventoryX, top + 82, 0xFFE5E9F2, true);
        ctx.drawText(textRenderer, Text.literal("Выбери два слота для обмена"), inventoryX + 104,
                top + 82, 0xFF8992A7, false);
        ctx.fill(inventoryX - 7, inventoryY - 7, inventoryX + 9 * STEP - 4,
                inventoryY + 3 * STEP + 70, 0x282B3442);

        for (int slot = 9; slot <= 35; slot++) {
            int index = slot - 9;
            drawSlot(ctx, slot, inventoryX + (index % 9) * STEP,
                    inventoryY + (index / 9) * STEP, mouseX, mouseY);
        }

        ctx.drawText(textRenderer, Text.literal("БЫСТРЫЙ ДОСТУП"), inventoryX,
                inventoryY + 3 * STEP + 7, 0xFF8992A7, false);
        for (int slot = 36; slot <= 44; slot++) {
            int index = slot - 36;
            drawSlot(ctx, slot, inventoryX + index * STEP,
                    inventoryY + 3 * STEP + 25, mouseX, mouseY);
        }

        // Settings column.
        int sx = left + 412;
        int sw = 184;
        ctx.fill(sx, top + 78, sx + sw, top + 300, 0x50343D4D);
        ctx.drawText(textRenderer, Text.literal("НАСТРОЙКИ"), sx + 14, top + 92, 0xFFE5E9F2, true);

        ctx.drawText(textRenderer, Text.literal("СОСТОЯНИЕ"), sx + 14, top + 121, 0xFF8992A7, false);
        int toggleY = top + 138;
        boolean toggleHover = inside(mouseX, mouseY, sx + 14, toggleY, sw - 28, 32);
        ctx.fill(sx + 14, toggleY, sx + sw - 14, toggleY + 32,
                toggleHover ? 0xA034373E : 0x7A25272D);
        ctx.drawText(textRenderer, Text.literal(SwapConfig.enabled ? "AutoSwap включён" : "AutoSwap выключен"),
                sx + 23, toggleY + 11, SwapConfig.enabled ? 0xFF65D6A6 : 0xFFFF8585, false);
        ctx.fill(sx + sw - 42, toggleY + 10, sx + sw - 23, toggleY + 22,
                SwapConfig.enabled ? 0xFF398D70 : 0xFF555D6D);
        int knobX = SwapConfig.enabled ? sx + sw - 31 : sx + sw - 41;
        ctx.fill(knobX, toggleY + 11, knobX + 9, toggleY + 21, 0xFFFFFFFF);

        ctx.drawText(textRenderer, Text.literal("КЛАВИША ОБМЕНА"), sx + 14, top + 185, 0xFF8992A7, false);
        int bindY = top + 202;
        boolean bindHover = inside(mouseX, mouseY, sx + 14, bindY, sw - 28, 34);
        ctx.fill(sx + 14, bindY, sx + sw - 14, bindY + 34,
                waitingForKey ? 0xFF234B89 : bindHover ? 0xA0303748 : 0x70252B38);
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal(waitingForKey ? "НАЖМИ КЛАВИШУ" : AutoSwapClient.getSwapKeyName()),
                sx + sw / 2, bindY + 12, 0xFFFFFFFF);

        ctx.drawText(textRenderer, Text.literal("ПАРА СЛОТОВ"), sx + 14, top + 252, 0xFF8992A7, false);
        ctx.drawText(textRenderer, Text.literal("A  " + shortName(SwapConfig.firstSlot)), sx + 14,
                top + 270, 0xFF65D6A6, false);
        ctx.drawText(textRenderer, Text.literal("B  " + shortName(SwapConfig.secondSlot)), sx + 14,
                top + 286, 0xFF6FA4FF, false);

        // Dedicated offhand tile, separate from the player inventory grid.
        ctx.drawText(textRenderer, Text.literal("ЛЕВАЯ РУКА"), offhandX - 3, top + 218, 0xFFE5E9F2, true);
        drawSlot(ctx, 45, offhandX, offhandY, mouseX, mouseY);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("OFFHAND"),
                offhandX + CELL / 2, offhandY + CELL + 7, 0xFFB8C2D6);

        ctx.fill(left + 20, top + PANEL_H - 42, left + PANEL_W - 20, top + PANEL_H - 41, 0xFF303544);
        ctx.drawText(textRenderer, Text.literal("ЛКМ: выбрать слот   •   Выбери A и B для обмена"),
                left + 22, top + PANEL_H - 27, 0xFF8992A7, false);
        ctx.drawText(textRenderer, Text.literal("O — открыть меню"),
                left + PANEL_W - 142, top + PANEL_H - 27, 0xFF8992A7, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawSlot(DrawContext ctx, int slot, int x, int y, int mouseX, int mouseY) {
        boolean selectedA = slot == SwapConfig.firstSlot;
        boolean selectedB = slot == SwapConfig.secondSlot;
        boolean pending = slot == pendingSlot;
        boolean hover = inside(mouseX, mouseY, x, y, CELL, CELL);
        int fill = pending ? 0xA049366F : selectedA ? 0xA0183A70 :
                selectedB ? 0xFF183A70 : hover ? 0xC0343C4D : 0x8A252B38;
        int edge = pending ? 0xFFB99AFF : selectedA ? 0xFF65D6A6 :
                selectedB ? 0xFFFFB86B : 0xB050535B;
        ctx.fill(x, y, x + CELL, y + CELL, edge);
        ctx.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, fill);
        ItemStack stack = getStack(slot);
        if (!stack.isEmpty()) {
            ctx.drawItem(stack, x + 10, y + 9);
            ctx.drawStackOverlay(textRenderer, stack, x + 10, y + 9);
        }
        if (selectedA || selectedB || pending) {
            String marker = pending ? "…" : selectedA ? "A" : "B";
            ctx.drawText(textRenderer, Text.literal(marker), x + 3, y + 2, 0xFFFFFFFF, true);
        }
        if (hover && !stack.isEmpty()) ctx.drawItemTooltip(textRenderer, stack, mouseX, mouseY);
    }

    private ItemStack getStack(int handlerSlot) {
        if (client == null || client.player == null) return ItemStack.EMPTY;
        if (handlerSlot == 45) return client.player.getOffHandStack();
        if (handlerSlot >= 36 && handlerSlot <= 44)
            return client.player.getInventory().getStack(handlerSlot - 36);
        return client.player.getInventory().getStack(handlerSlot);
    }

    private String shortName(int slot) {
        if (slot == 45) return "Левая рука";
        ItemStack stack = getStack(slot);
        String name = stack.isEmpty() ? "Пусто" : stack.getName().getString();
        if (slot >= 36 && slot <= 44) return "Хотбар " + (slot - 35) + " · " + name;
        return name.length() > 18 ? name.substring(0, 17) + "…" : name;
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int slot = slotAt(mouseX, mouseY);
        if (slot >= 0) {
            choose(slot);
            return true;
        }

        int sx = left + 412;
        if (inside(mouseX, mouseY, sx + 14, top + 138, 156, 32)) {
            SwapConfig.enabled = !SwapConfig.enabled;
            SwapConfig.save();
            return true;
        }
        if (inside(mouseX, mouseY, sx + 14, top + 202, 156, 34)) {
            waitingForKey = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int slotAt(double mx, double my) {
        for (int slot = 9; slot <= 35; slot++) {
            int index = slot - 9;
            int x = inventoryX + (index % 9) * STEP;
            int y = inventoryY + (index / 9) * STEP;
            if (inside(mx, my, x, y, CELL, CELL)) return slot;
        }
        for (int slot = 36; slot <= 44; slot++) {
            int index = slot - 36;
            if (inside(mx, my, inventoryX + index * STEP,
                    inventoryY + 3 * STEP + 25, CELL, CELL)) return slot;
        }
        if (inside(mx, my, offhandX, offhandY, CELL, CELL)) return 45;
        return -1;
    }

    private void choose(int slot) {
        if (pendingSlot < 0) {
            pendingSlot = slot;
        } else if (pendingSlot == slot) {
            pendingSlot = -1;
        } else {
            SwapConfig.firstSlot = pendingSlot;
            SwapConfig.secondSlot = slot;
            SwapConfig.save();
            pendingSlot = -1;
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey) {
            if (keyCode == 256) {
                waitingForKey = false;
            } else {
                AutoSwapClient.setSwapKey(keyCode, scanCode);
                waitingForKey = false;
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
