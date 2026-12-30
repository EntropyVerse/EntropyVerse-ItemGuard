package org.entropyverse.itemguard;

public final class NotificationCooldown {
  private long last;
  private boolean shown;

  public boolean acquire(long now) {
    if (shown && now - last < 2_000_000_000L) return false;
    shown = true;
    last = now;
    return true;
  }
}
