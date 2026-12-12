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
    // Briefly lock gameplay input while the inventory swap is being processed.
    private static int swapLockTicks = 0;
    private static float lockedYaw;
    private static float lockedPitch;

    @Override
    public void onInitializeClient() {
        SwapConfig.load();
        swapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoswap.swap", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, "category.autoswap"));
        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoswap.config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.autoswap"));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (swapLockTicks > 0 && client.player != null) {
                blockPlayerControls(client);
                swapLockTicks--;
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (configKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) client.setScreen(new AutoSwapScreen());
            }
            while (swapKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) performSwap(client);
            }
        });
    }

    public static String getSwapKeyName() {
        return swapKey == null ? "F" : swapKey.getBoundKeyLocalizedText().getString();
    }

    public static void setSwapKey(int keyCode, int scanCode) {
        if (swapKey == null) return;
        swapKey.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
        KeyBinding.updateKeysByCode();
        MinecraftClient.getInstance().options.write();
    }

    private static void performSwap(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null || client.currentScreen != null || swapLockTicks > 0) return;

        int a = SwapConfig.firstSlot;
        int b = SwapConfig.secondSlot;
        if (!SwapConfig.valid(a) || !SwapConfig.valid(b) || a == b) {
            client.player.sendMessage(Text.literal("§cAutoSwap: выбери два разных слота в меню O."), true);
            return;
        }

        var handler = client.player.playerScreenHandler;
        if (!handler.getCursorStack().isEmpty()) {
            client.player.sendMessage(Text.literal("§cAutoSwap: сначала убери предмет с курсора."), true);
            return;
        }

        // Lock movement and gameplay actions for the next two client ticks (~100 ms).
        // The lock is applied after validation so failed swaps never freeze the player.
        lockedYaw = client.player.getYaw();
        lockedPitch = client.player.getPitch();
        swapLockTicks = 2;

        // Offhand is swapped through Minecraft's dedicated SWAP action (button 40).
        // This avoids the old three-click cursor sequence, which could leave the cursor
        // holding an item or be rejected by a server while the inventory screen is closed.
        if (a == 45 || b == 45) {
            int inventorySlot = a == 45 ? b : a;
            client.interactionManager.clickSlot(handler.syncId, inventorySlot, 40, SlotActionType.SWAP, client.player);
        } else {
            // General inventory-to-inventory exchange. The cursor starts and ends empty.
            client.interactionManager.clickSlot(handler.syncId, a, 0, SlotActionType.PICKUP, client.player);
            client.interactionManager.clickSlot(handler.syncId, b, 0, SlotActionType.PICKUP, client.player);
            client.interactionManager.clickSlot(handler.syncId, a, 0, SlotActionType.PICKUP, client.player);
        }
    }

    private static void blockPlayerControls(MinecraftClient client) {
        var options = client.options;
        options.forwardKey.setPressed(false);
        options.backKey.setPressed(false);
        options.leftKey.setPressed(false);
        options.rightKey.setPressed(false);
        options.jumpKey.setPressed(false);
        options.sneakKey.setPressed(false);
        options.sprintKey.setPressed(false);
        options.attackKey.setPressed(false);
        options.useKey.setPressed(false);
        options.pickItemKey.setPressed(false);
        options.dropKey.setPressed(false);
        options.inventoryKey.setPressed(false);
        options.swapHandsKey.setPressed(false);
        for (KeyBinding key : options.hotbarKeys) key.setPressed(false);

        // Prevent existing momentum from carrying the player during the short lock.
        client.player.setVelocity(0.0, 0.0, 0.0);
        client.player.setSprinting(false);
        // Discard mouse-look changes as well, keeping the camera fixed during the lock.
        client.player.setYaw(lockedYaw);
        client.player.setPitch(lockedPitch);
    }
}
