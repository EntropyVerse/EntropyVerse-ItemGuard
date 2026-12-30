package org.entropyverse.itemguard;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ItemGuardClient implements ClientModInitializer {
  private static final Logger LOGGER = LoggerFactory.getLogger("entropyverse_itemguard");
  private static final ServerTracker TRACKER = new ServerTracker();
  private static final NotificationCooldown NOTICES = new NotificationCooldown();
  private static final SafeUseFeedback SAFE_FEEDBACK = new SafeUseFeedback();
  private static ProtectionConfig config;
  private static boolean debug; // Deliberately not persisted; Java startup default is false.
  private static boolean transitioning;

  @Override
  public void onInitializeClient() {
    Path path = FabricLoader.getInstance().getConfigDir().resolve("entropyverse_itemguard.json");
    config = new ProtectionConfig(path);
    if (config.loadWarning() != null)
      LOGGER.warn("Invalid ItemGuard config ({}); protection defaults ON", config.loadWarning());
    ClientCommandRegistrationCallback.EVENT.register(
        (dispatcher, access) ->
            dispatcher.register(
                literal("itemguard")
                    .then(literal("on").executes(c -> setEnabled(true)))
                    .then(literal("off").executes(c -> setEnabled(false)))
                    .then(
                        literal("debug")
                            .then(literal("on").executes(c -> setDebug(true)))
                            .then(literal("off").executes(c -> setDebug(false)))
                            .then(literal("status").executes(c -> status())))));
    ClientTickEvents.START_CLIENT_TICK.register(mc -> beforePlayerTick());
    ClientTickEvents.END_CLIENT_TICK.register(mc -> finishUseFeedback());
    ClientLifecycleEvents.CLIENT_STOPPING.register(
        mc -> {
          config.close();
          try {
            if (!config.await(2))
              LOGGER.warn("ItemGuard config writer did not finish before shutdown");
          } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
          }
        });
  }

  public static ServerTracker tracker() {
    return TRACKER;
  }

  public static boolean enabled() {
    return config == null || config.enabled();
  }

  public static boolean debug() {
    return debug;
  }

  private static String address() {
    Minecraft mc = Minecraft.getInstance();
    return mc.isSingleplayer() || mc.getCurrentServer() == null ? null : mc.getCurrentServer().ip;
  }

  /** No protocol-global observer: only Minecraft's active play handler is consulted. */
  public static void refresh() {
    Minecraft mc = Minecraft.getInstance();
    ClientPacketListener net = mc.getConnection();
    String display = null;
    if (net != null && mc.player != null) {
      // Local UUID is used only for lookup. It is never logged, saved or used for authorization.
      var entry = net.getPlayerInfo(mc.player.getUUID());
      if (entry != null && entry.getTabListDisplayName() != null)
        display = entry.getTabListDisplayName().getString();
    }
    boolean ready =
        !transitioning
            && net != null
            && net.getConnection().isConnected()
            && net.getConnection().getPacketListener() == net;
    TRACKER.observe(
        ServerTracker.isBiliCraft(address()),
        ready,
        net,
        mc.level,
        mc.player,
        display,
        System.nanoTime());
  }

  public static void configuration(ClientPacketListener source) {
    Minecraft mc = Minecraft.getInstance();
    // Packet handlers may first be entered on a network thread before vanilla dispatches them.
    if (!mc.isSameThread() || mc.getConnection() != source) return;
    transitioning = true;
    if (ServerTracker.isBiliCraft(address())) TRACKER.beginSwitch();
    refresh();
    interruptOngoing(); // Release while the old handler is still in PLAY, before vanilla
    // reconfiguration.
  }

  public static void playReady(ClientPacketListener source) {
    Minecraft mc = Minecraft.getInstance();
    if (!mc.isSameThread() || mc.getConnection() != source) return;
    transitioning = false;
    refresh();
  }

  public static void beforePlayerTick() {
    refresh();
    interruptOngoing();
  }

  /** Shared by game-mode use, final outbound item-use guard and continued-use cancellation. */
  public static boolean block(ItemStack stack, InteractionHand hand, String entry) {
    refresh();
    ItemMatcher.Kind kind = ItemMatcher.classify(stack);
    if (!ProtectionPolicy.blocks(enabled(), debug, TRACKER.state(), kind)) return false;
    SAFE_FEEDBACK.blocked();
    if (debug)
      LOGGER.info(
          "[ItemGuard DEBUG] result=BLOCKED state={} item={} hand={} entry={}",
          TRACKER.state(),
          net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()),
          hand,
          entry);
    if (NOTICES.acquire(System.nanoTime())) {
      boolean cod = kind == ItemMatcher.Kind.DEBUG_COD;
      Component message =
          cod
              ? PlayerMessages.message(
                  "itemguard.block.debug", PlayerMessages.YELLOW, true, stateText())
              : PlayerMessages.message(
                  PlayerMessages.appleBlockKey(TRACKER.state()), PlayerMessages.YELLOW, false);
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) mc.player.displayClientMessage(message, true);
    }
    return true;
  }

  public static void queueSafeUseFeedback(
      net.minecraft.world.entity.player.Player player, InteractionHand hand) {
    refresh();
    if (enabled()
        && TRACKER.state() == ServerState.HY
        && ItemMatcher.classify(player.getUseItem()) == ItemMatcher.Kind.SPECIAL_APPLE)
      SAFE_FEEDBACK.begin(player, hand, player.getUseItem());
  }

  public static void finishUseFeedback() {
    refresh();
    var player = Minecraft.getInstance().player;
    boolean using = player != null && player.isUsingItem();
    boolean eligible =
        enabled()
            && TRACKER.state() == ServerState.HY
            && using
            && ItemMatcher.classify(player.getUseItem()) == ItemMatcher.Kind.SPECIAL_APPLE;
    if (SAFE_FEEDBACK.finish(
        player,
        using ? player.getUsedItemHand() : null,
        using ? player.getUseItem() : null,
        using,
        eligible)) {
      player.displayClientMessage(
          PlayerMessages.message("itemguard.allow.apple", PlayerMessages.BLUE, false), true);
    }
  }

  private static void interruptOngoing() {
    Minecraft mc = Minecraft.getInstance();
    if (mc.player == null || !mc.player.isUsingItem()) return;
    InteractionHand hand = mc.player.getUsedItemHand();
    if (!block(mc.player.getUseItem(), hand, "continued_use")) return;
    var net = mc.getConnection();
    if (mc.gameMode != null
        && net != null
        && net.getConnection().isConnected()
        && net.getConnection().getPacketListener() == net) mc.gameMode.releaseUsingItem(mc.player);
    else mc.player.stopUsingItem();
  }

  private static int setEnabled(boolean value) {
    config
        .setEnabled(value)
        .whenComplete(
            (unused, error) -> {
              if (error != null) {
                LOGGER.warn(
                    "ItemGuard switch changed in memory but config save failed: {}",
                    error.getClass().getSimpleName());
                Minecraft.getInstance().execute(() -> chat("itemguard.config.failed"));
              }
            });
    chat(value ? "itemguard.enabled" : "itemguard.disabled");
    if (value) beforePlayerTick();
    return 1;
  }

  private static int setDebug(boolean value) {
    debug = value;
    chat(value ? "itemguard.debug.enabled" : "itemguard.debug.disabled");
    if (value) {
      if (!enabled()) chat("itemguard.debug.master_off");
      beforePlayerTick();
    }
    return 1;
  }

  private static Component stateText() {
    return Component.translatable(
        "itemguard.state." + TRACKER.state().name().toLowerCase(Locale.ROOT));
  }

  private static Component onOff(boolean value) {
    return Component.translatable(value ? "itemguard.value.on" : "itemguard.value.off");
  }

  private static void chat(String key, Object... args) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.player != null)
      mc.player.displayClientMessage(
          PlayerMessages.message(key, PlayerMessages.chatColor(key), false, args), false);
  }

  private static Component positions(List<InventoryDetection.Slot> slots) {
    if (slots.isEmpty()) return Component.translatable("itemguard.value.none");
    var out = Component.empty();
    for (var slot : slots) {
      if (!out.getSiblings().isEmpty()) out.append(", ");
      out.append(
          slot.index() == 40
              ? Component.translatable("itemguard.slot.offhand", slot.count())
              : Component.translatable(
                  slot.index() < 9 ? "itemguard.slot.hotbar" : "itemguard.slot.storage",
                  slot.index() < 9 ? slot.index() + 1 : slot.index() - 8,
                  slot.count()));
    }
    return out;
  }

  private static int status() {
    refresh();
    Minecraft mc = Minecraft.getInstance();
    String version =
        FabricLoader.getInstance()
            .getModContainer("entropyverse_itemguard")
            .orElseThrow()
            .getMetadata()
            .getVersion()
            .getFriendlyString();
    chat("itemguard.status.version", version);
    chat("itemguard.status.switches", onOff(enabled()), onOff(debug));
    chat(
        "itemguard.status.server",
        address() == null ? "—" : address(),
        stateText(),
        TRACKER.candidate().name());
    boolean candidateValid =
        TRACKER.candidate() == ServerTracker.Candidate.HY
            || TRACKER.candidate() == ServerTracker.Candidate.FC;
    String stability =
        TRACKER.state() == ServerState.SWITCHING
            ? (candidateValid ? "observing" : "waiting")
            : TRACKER.state() == ServerState.UNKNOWN
                ? "waiting"
                : TRACKER.state() == ServerState.OUTSIDE_BILICRAFT ? "outside" : "stable";
    chat(
        "itemguard.status.stability",
        Component.translatable("itemguard.stability." + stability),
        TRACKER.remainingMillis(System.nanoTime()),
        1000);
    String policy =
        !enabled()
            ? "off"
            : TRACKER.state() == ServerState.OUTSIDE_BILICRAFT
                ? "outside"
                : TRACKER.state() == ServerState.HY ? "allow" : "block";
    chat("itemguard.status.policy", Component.translatable("itemguard.policy." + policy));
    if (mc.player == null) {
      chat("itemguard.status.no_player");
      return 1;
    }
    var result =
        InventoryDetection.scan(
            i -> mc.player.getInventory().getItem(i), mc.player.getOffhandItem());
    chat(
        "itemguard.status.apples",
        Component.translatable(
            result.apples() > 0 ? "itemguard.value.found" : "itemguard.value.not_found"),
        result.apples(),
        positions(result.appleSlots()),
        result.apples() == 0 ? "—" : ItemMatcher.SPECIAL_TYPE);
    chat(
        "itemguard.status.cod",
        Component.translatable(
            result.cod() > 0 ? "itemguard.value.found" : "itemguard.value.not_found"),
        result.cod(),
        positions(result.codSlots()));
    return 1;
  }
}
