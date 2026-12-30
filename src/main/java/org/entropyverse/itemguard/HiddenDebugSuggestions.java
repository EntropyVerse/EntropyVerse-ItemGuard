package org.entropyverse.itemguard;

import com.mojang.brigadier.suggestion.Suggestions;

/** Presentation filter only. Command nodes and their parse/execution requirements stay intact. */
public final class HiddenDebugSuggestions {
  private HiddenDebugSuggestions() {}

  public static boolean applies(String input, int cursor) {
    String head = input.substring(0, Math.min(Math.max(cursor, 0), input.length())).stripLeading();
    if (head.startsWith("/")) head = head.substring(1);
    return head.startsWith("itemguard ");
  }

  public static Suggestions filter(String input, int cursor, Suggestions original) {
    if (!applies(input, cursor)) return original;
    String head = input.substring(0, Math.min(cursor, input.length())).stripLeading();
    if (head.startsWith("/")) head = head.substring(1);
    String remainder = head.substring("itemguard ".length()).stripLeading();
    boolean inDebug = remainder.equals("debug") || remainder.startsWith("debug ");
    var visible =
        original.getList().stream()
            .filter(suggestion -> !inDebug && !suggestion.getText().equals("debug"))
            .toList();
    return new Suggestions(original.getRange(), visible);
  }
}
