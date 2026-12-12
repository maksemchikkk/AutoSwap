package com.example.autoswap;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class AutoSwapScreen extends Screen {
    private static final int CELL = 36;
    private static final int STEP = 40;
    private int gridX;
    private int gridY;
    private int offhandX;
    private int offhandY;
    private int pendingSlot = -1;
    private boolean waitingForKey = false;

    public AutoSwapScreen() { super(Text.literal("AutoSwap")); }

    @Override
    protected void init() {
        gridX = width / 2 - 218;
        gridY = (height - 360) / 2 + 75;
        offhandX = gridX + 9 * STEP + 28;
        offhandY = gridY + STEP;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);

        int panelW = 540;
        int panelH = 360;
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;
        ctx.fill(left, top, left + panelW, top + panelH, 0xF0181B24);
        ctx.fill(left, top, left + panelW, top + 2, 0xFF8B5CF6);
        ctx.drawText(textRenderer, Text.literal("AUTOSWAP"), left + 20, top + 15, 0xFFFFFFFF, false);
        ctx.drawText(textRenderer, Text.literal("Выбери два слота инвентаря для обмена"), left + 20, top + 34, 0xFFB8C0D4, false);

        ctx.drawText(textRenderer, Text.literal("ИНВЕНТАРЬ"), gridX, gridY - 20, 0xFFE2E8F0, false);
        // Main inventory rows (handler slots 9-35).
        for (int slot = 9; slot <= 35; slot++) {
            int index = slot - 9;
            drawSlot(ctx, slot, gridX + (index % 9) * STEP, gridY + (index / 9) * STEP, mouseX, mouseY);
        }
        ctx.drawText(textRenderer, Text.literal("ПАНЕЛЬ БЫСТРОГО ДОСТУПА"), gridX, gridY + 3 * STEP + 2, 0xFF9AA4B8, false);
        for (int slot = 36; slot <= 44; slot++) {
            int index = slot - 36;
            drawSlot(ctx, slot, gridX + index * STEP, gridY + 3 * STEP + 20, mouseX, mouseY);
        }

        ctx.drawText(textRenderer, Text.literal("ЛЕВАЯ РУКА"), offhandX - 6, gridY - 20, 0xFFE2E8F0, false);
        drawSlot(ctx, 45, offhandX, offhandY, mouseX, mouseY);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("OFF"), offhandX + CELL / 2, offhandY + CELL + 6, 0xFFB8C0D4);

        int infoY = top + panelH - 82;
        ctx.fill(left + 18, infoY, left + panelW - 18, infoY + 1, 0xFF343B4B);
        String aName = slotName(SwapConfig.firstSlot);
        String bName = slotName(SwapConfig.secondSlot);
        ctx.drawText(textRenderer, Text.literal("A  " + aName), left + 22, infoY + 10, 0xFF60D6A5, false);
        ctx.drawText(textRenderer, Text.literal("B  " + bName), left + 22, infoY + 27, 0xFFFFB86B, false);

        int keyX = left + panelW - 178;
        int keyY = infoY + 8;
        boolean keyHover = inside(mouseX, mouseY, keyX, keyY, 154, 28);
        ctx.fill(keyX, keyY, keyX + 154, keyY + 28, waitingForKey ? 0xFF5B3C99 : keyHover ? 0xFF343B4B : 0xFF252B37);
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal(waitingForKey ? "Нажми клавишу..." : "БИНД: " + AutoSwapClient.getSwapKeyName()),
                keyX + 77, keyY + 9, 0xFFFFFFFF);

        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Нажми O, чтобы открыть меню. Нажми выбранный бинд в игре для обмена."), width / 2, top + panelH - 22, 0xFF9AA4B8);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawSlot(DrawContext ctx, int slot, int x, int y, int mouseX, int mouseY) {
        boolean selectedA = slot == SwapConfig.firstSlot;
        boolean selectedB = slot == SwapConfig.secondSlot;
        boolean pending = slot == pendingSlot;
        boolean hover = inside(mouseX, mouseY, x, y, CELL, CELL);
        int fill = pending ? 0xFF51417C : selectedA ? 0xFF245A4B : selectedB ? 0xFF72502D : hover ? 0xFF343D4D : 0xFF252B37;
        int edge = pending ? 0xFFB69CFF : selectedA ? 0xFF60D6A5 : selectedB ? 0xFFFFB86B : 0xFF454D5D;
        ctx.fill(x, y, x + CELL, y + CELL, edge);
        ctx.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, fill);
        ItemStack stack = getStack(slot);
        if (!stack.isEmpty()) {
            ctx.drawItem(stack, x + 10, y + 9);
            ctx.drawStackOverlay(textRenderer, stack, x + 10, y + 9);
        }
        if (selectedA || selectedB || pending) {
            String marker = pending ? "..." : selectedA ? "A" : "B";
            ctx.drawText(textRenderer, Text.literal(marker), x + 2, y + 2, 0xFFFFFFFF, true);
        }
        if (hover && !stack.isEmpty()) ctx.drawItemTooltip(textRenderer, stack, mouseX, mouseY);
    }

    private ItemStack getStack(int handlerSlot) {
        if (client == null || client.player == null) return ItemStack.EMPTY;
        if (handlerSlot == 45) return client.player.getOffHandStack();
        if (handlerSlot >= 36 && handlerSlot <= 44) return client.player.getInventory().getStack(handlerSlot - 36);
        return client.player.getInventory().getStack(handlerSlot);
    }

    private String slotName(int slot) {
        if (slot == 45) return "Левая рука";
        ItemStack stack = getStack(slot);
        String item = stack.isEmpty() ? "Пусто" : stack.getName().getString();
        if (slot >= 36 && slot <= 44) return "Хотбар " + (slot - 35) + " · " + item;
        return "Инвентарь · " + item;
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
        int panelW = 540;
        int left = (width - panelW) / 2;
        int infoY = (height - 360) / 2 + 360 - 82;
        int keyX = left + panelW - 178;
        if (inside(mouseX, mouseY, keyX, infoY + 8, 154, 28)) {
            waitingForKey = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int slotAt(double mx, double my) {
        for (int slot = 9; slot <= 35; slot++) {
            int index = slot - 9;
            int x = gridX + (index % 9) * STEP;
            int y = gridY + (index / 9) * STEP;
            if (inside(mx, my, x, y, CELL, CELL)) return slot;
        }
        for (int slot = 36; slot <= 44; slot++) {
            int index = slot - 36;
            int x = gridX + index * STEP;
            int y = gridY + 3 * STEP + 20;
            if (inside(mx, my, x, y, CELL, CELL)) return slot;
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
