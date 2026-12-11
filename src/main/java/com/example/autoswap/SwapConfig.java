package com.example.autoswap;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class SwapConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autoswap.properties");
    public static int firstSlot = 36; // hotbar slot 1 in PlayerScreenHandler
    public static int secondSlot = 45; // offhand

    private SwapConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            firstSlot = valid(Integer.parseInt(p.getProperty("firstSlot", "36"))) ? Integer.parseInt(p.getProperty("firstSlot", "36")) : 36;
            secondSlot = valid(Integer.parseInt(p.getProperty("secondSlot", "45"))) ? Integer.parseInt(p.getProperty("secondSlot", "45")) : 45;
        } catch (Exception ignored) { firstSlot = 36; secondSlot = 45; }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("firstSlot", Integer.toString(firstSlot));
        p.setProperty("secondSlot", Integer.toString(secondSlot));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "AutoSwap settings"); }
        } catch (IOException e) { AutoSwapClient.LOGGER.error("Could not save AutoSwap config", e); }
    }

    public static boolean valid(int slot) { return (slot >= 9 && slot <= 44) || slot == 45; }
}
