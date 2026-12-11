package com.example.autoswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoSwapClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("autoswap");
    private static KeyBinding swapKey;
    private static KeyBinding configKey;

    @Override
    public void onInitializeClient() {
        SwapConfig.load();
        swapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoswap.swap", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, "category.autoswap"));
        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoswap.config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.autoswap"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (configKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new AutoSwapScreen());
                }
            }
            while (swapKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) performSwap(client);
            }
        });
    }

    private static void performSwap(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;
        if (client.currentScreen != null) return;
        if (SwapConfig.firstSlot == SwapConfig.secondSlot) {
            client.player.sendMessage(Text.literal("§cAutoSwap: выбраны одинаковые слоты."), true);
            return;
        }

        var handler = client.player.playerScreenHandler;
        // A non-empty carried stack would make the three-click swap unsafe.
        if (!handler.getCursorStack().isEmpty()) {
            client.player.sendMessage(Text.literal("§cAutoSwap: сначала убери предмет с курсора."), true);
            return;
        }
        int a = SwapConfig.firstSlot;
        int b = SwapConfig.secondSlot;
        if (!SwapConfig.valid(a) || !SwapConfig.valid(b)) return;

        // PlayerScreenHandler (syncId 0) remains active while the inventory GUI is closed.
        // PICKUP A -> PICKUP B -> PICKUP A exchanges any two supported inventory slots.
        client.interactionManager.clickSlot(handler.syncId, a, 0, SlotActionType.PICKUP, client.player);
        client.interactionManager.clickSlot(handler.syncId, b, 0, SlotActionType.PICKUP, client.player);
        client.interactionManager.clickSlot(handler.syncId, a, 0, SlotActionType.PICKUP, client.player);
    }
}
