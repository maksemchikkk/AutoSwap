# AutoSwap Fabric 1.21.4 (v1.1.0)

Client-side Fabric mod for Minecraft 1.21.4.

## Controls
- `F` — exchange the two selected slots without opening the inventory.
- `O` — open the visual AutoSwap settings screen.
- In the settings screen, click two inventory cells to select the pair. The offhand is shown separately as **ЛЕВАЯ РУКА**.
- Click the bind button in the settings screen, then press the key you want to use for swapping.

The configuration is saved to `.minecraft/config/autoswap.properties`. The key binding is saved in Minecraft's normal options.

## Build
Use Java 21 and Gradle 8.11.1:

```bash
gradle build
```

The mod jar is produced in `build/libs/`.
