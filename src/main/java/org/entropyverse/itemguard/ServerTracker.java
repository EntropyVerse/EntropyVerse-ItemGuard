package org.entropyverse.itemguard;

import java.util.Locale;
import java.util.regex.Pattern;

/** Small client-thread state machine. Timestamps are monotonic and never written to disk. */
public final class ServerTracker {
  public static final long STABLE_NANOS = 1_000_000_000L;

  public enum Candidate {
    HY,
    FC,
    NONE,
    CONFLICT
  }

  private static final Pattern TOKEN = Pattern.compile("[<＜]\\s*(HY|FC)\\s*[>＞]");
  private ServerState state = ServerState.OUTSIDE_BILICRAFT;
  private Candidate candidate = Candidate.NONE;
  private long candidateSince;
  private Object handler, world, player;

  public static boolean isBiliCraft(String address) {
    if (address == null) return false;
    String host = address.strip().toLowerCase(Locale.ROOT);
    if (host.startsWith("[") || host.indexOf(':') != host.lastIndexOf(':')) return false;
    int colon = host.indexOf(':');
    if (colon >= 0) {
      if (!host.substring(colon + 1).matches("[0-9]{1,5}")) return false;
      int port = Integer.parseInt(host.substring(colon + 1));
      if (port < 1 || port > 65535) return false;
      host = host.substring(0, colon);
    }
    if (host.endsWith(".")) host = host.substring(0, host.length() - 1);
    if (!host.matches("[a-z0-9]+(?:[a-z0-9.-]*[a-z0-9])?")) return false;
    if (host.contains("..")) return false;
    return host.equals("bilicraft.com") || host.endsWith(".bilicraft.com");
  }

  /** Read only Display Name, never the name/profile of another player or rendered roster. */
  public static Candidate parse(String displayName) {
    if (displayName == null) return Candidate.NONE;
    String text = displayName.replaceAll("§[0-9a-fk-orA-FK-OR]", "").strip();
    var matcher = TOKEN.matcher(text);
    Candidate first = Candidate.NONE;
    while (matcher.find()) {
      Candidate next = Candidate.valueOf(matcher.group(1));
      if (first == Candidate.NONE) {
        if (matcher.start() != 0) return Candidate.NONE;
        first = next;
      } else if (first != next) return Candidate.CONFLICT;
    }
    return first;
  }

  public void beginSwitch() {
    state = ServerState.SWITCHING;
    candidate = Candidate.NONE;
    handler = world = player = null;
  }

  public void observe(
      boolean scoped,
      boolean ready,
      Object newHandler,
      Object newWorld,
      Object newPlayer,
      String displayName,
      long now) {
    if (!scoped) {
      state = ServerState.OUTSIDE_BILICRAFT;
      candidate = Candidate.NONE;
      handler = world = player = null;
      return;
    }
    if (!ready || newHandler == null || newWorld == null || newPlayer == null) {
      candidate = Candidate.NONE;
      handler = world = player = null;
      if (state != ServerState.SWITCHING) state = ServerState.UNKNOWN;
      return;
    }
    boolean changedEnvironment = handler != newHandler || world != newWorld || player != newPlayer;
    handler = newHandler;
    world = newWorld;
    player = newPlayer;
    Candidate next = parse(displayName);
    if (next == Candidate.NONE || next == Candidate.CONFLICT) {
      candidate = next;
      state = ServerState.UNKNOWN;
      return;
    }
    if (changedEnvironment || next != candidate) {
      candidate = next;
      candidateSince = now;
      state = ServerState.SWITCHING;
    }
    if (now - candidateSince >= STABLE_NANOS)
      state = next == Candidate.HY ? ServerState.HY : ServerState.FC;
  }

  public ServerState state() {
    return state;
  }

  public Candidate candidate() {
    return candidate;
  }

  public long remainingMillis(long now) {
    if (state != ServerState.SWITCHING
        || candidate == Candidate.NONE
        || candidate == Candidate.CONFLICT) return 0;
    return Math.max(0, (STABLE_NANOS - (now - candidateSince) + 999_999) / 1_000_000);
  }
}
