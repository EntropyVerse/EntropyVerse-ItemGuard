package org.entropyverse.itemguard;

/** Pure shared decision for every item, hand and entry point. */
public final class ProtectionPolicy {
  private ProtectionPolicy() {}

  public static boolean blocks(
      boolean enabled, boolean debug, ServerState state, ItemMatcher.Kind kind) {
    return enabled
        && state != ServerState.OUTSIDE_BILICRAFT
        && state != ServerState.HY
        && (kind == ItemMatcher.Kind.SPECIAL_APPLE
            || (debug && kind == ItemMatcher.Kind.DEBUG_COD));
  }
}
