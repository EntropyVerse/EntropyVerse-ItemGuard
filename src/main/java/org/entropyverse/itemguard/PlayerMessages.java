package org.entropyverse.itemguard;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Static RGB components. Every brand fragment and the body have independent styles. */
public final class PlayerMessages {
  public static final int GRAY = 0xAAAAAA, CYAN = 0x55FFFF, MAGENTA = 0xFF55FF;
  public static final int GREEN = 0x55FF55, RED = 0xFF5555, BLUE = 0x55AAFF, YELLOW = 0xFFFF55;

  private PlayerMessages() {}

  private static MutableComponent colored(String text, int color) {
    return Component.literal(text).withStyle(style -> style.withColor(color));
  }

  public static MutableComponent message(String key, int bodyColor, boolean debug, Object... args) {
    MutableComponent root =
        Component.empty()
            .append(colored("[", GRAY))
            .append(colored("EntropyVerse", CYAN))
            .append(colored(" · ", GRAY))
            .append(colored("ItemGuard", MAGENTA));
    if (debug) root.append(colored(" DEBUG", GRAY));
    return root.append(colored("] ", GRAY))
        .append(Component.translatable(key, args).withStyle(style -> style.withColor(bodyColor)));
  }

  public static int chatColor(String key) {
    return switch (key) {
      case "itemguard.enabled", "itemguard.debug.enabled" -> GREEN;
      case "itemguard.disabled", "itemguard.config.failed", "itemguard.debug.master_off" -> RED;
      default -> GRAY;
    };
  }

  public static String appleBlockKey(ServerState state) {
    return switch (state) {
      case FC -> "itemguard.block.apple.fc";
      case SWITCHING -> "itemguard.block.apple.switching";
      default -> "itemguard.block.apple.unknown";
    };
  }
}
