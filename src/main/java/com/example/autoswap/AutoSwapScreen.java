package com.example.autoswap;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class AutoSwapScreen extends Screen {
    private static final int CELL_W = 34;
    private static final int CELL_H = 24;
    private static final int GAP = 3;
    private int gridX;
    private int gridY;
    private int pendingSlot = -1;

    public AutoSwapScreen() { super(Text.literal("AutoSwap — настройки")); }

    @Override
    protected void init() {
        clearChildren();
        gridX = (width - (9 * CELL_W + 8 * GAP)) / 2;
        gridY = 88;

        // Main inventory (handler slots 9-35), followed by hotbar (36-44).
        for (int slot = 9; slot <= 44; slot++) {
            final int id = slot;
            int index = slot - 9;
            int x = gridX + (index % 9) * (CELL_W + GAP);
            int y = gridY + (index / 9) * (CELL_H + GAP);
            addDrawableChild(ButtonWidget.builder(slotLabel(id), button -> choose(id))
                    .dimensions(x, y, CELL_W, CELL_H).build());
        }
        // Offhand slot.
        addDrawableChild(ButtonWidget.builder(slotLabel(45), button -> choose(45))
                .dimensions(gridX + 4 * (CELL_W + GAP), gridY + 4 * (CELL_H + GAP) + 8, CELL_W, CELL_H).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), button -> close())
                .dimensions(width / 2 - 50, height - 32, 100, 20).build());
    }

    private Text slotLabel(int slot) {
        String marker;
        if (pendingSlot >= 0) marker = slot == pendingSlot ? "A" : "";
        else marker = slot == SwapConfig.firstSlot ? "A" : slot == SwapConfig.secondSlot ? "B" : "";
        return Text.literal(marker.isEmpty() ? Integer.toString(slot) : marker + ":" + slot);
    }

    private void choose(int slot) {
        if (!SwapConfig.valid(slot)) return;
        if (pendingSlot < 0) {
            pendingSlot = slot;
        } else if (pendingSlot != slot) {
            SwapConfig.firstSlot = pendingSlot;
            SwapConfig.secondSlot = slot;
            pendingSlot = -1;
            SwapConfig.save();
        } else {
            pendingSlot = -1;
        }
        clearAndInit();
    }

    private String itemName(int handlerSlot) {
        if (client == null || client.player == null) return "—";
        ItemStack stack;
        if (handlerSlot == 45) stack = client.player.getOffHandStack();
        else if (handlerSlot >= 36 && handlerSlot <= 44) stack = client.player.getInventory().getStack(handlerSlot - 36);
        else stack = client.player.getInventory().getStack(handlerSlot);
        return stack.isEmpty() ? "пусто" : stack.getCount() + " × " + stack.getName().getString();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 24, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Нажми на два слота, которые нужно менять местами"), width / 2, 47, 0xD0D0D0);
        if (pendingSlot >= 0) {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("Первый слот: " + pendingSlot + " — " + itemName(pendingSlot) + " | теперь выбери второй"), width / 2, 62, 0x55FFFF);
        } else {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("A: " + SwapConfig.firstSlot + " — " + itemName(SwapConfig.firstSlot)), width / 2, 62, 0x55FFFF);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("B: " + SwapConfig.secondSlot + " — " + itemName(SwapConfig.secondSlot)), width / 2, 74, 0xFFAA55);
        }
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Инвентарь: 9–35 | Хотбар: 36–44 | Вторая рука: 45"), width / 2, gridY + 5 * (CELL_H + GAP) + 8, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
}
