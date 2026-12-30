package org.entropyverse.itemguard;

/**
 * One pending visual confirmation per observed new use, consumed only after the use path finishes.
 */
public final class SafeUseFeedback {
  private Object owner, hand, item;
  private boolean pending, blocked;

  public void begin(Object owner, Object hand, Object item) {
    if (blocked) return;
    this.owner = owner;
    this.hand = hand;
    this.item = item;
    pending = true;
  }

  public void blocked() {
    pending = false;
    blocked = true;
    owner = hand = item = null;
  }

  public boolean finish(Object owner, Object hand, Object item, boolean using, boolean eligible) {
    boolean show =
        pending
            && !blocked
            && using
            && eligible
            && this.owner == owner
            && this.hand == hand
            && this.item == item;
    pending = blocked = false;
    this.owner = this.hand = this.item = null;
    return show;
  }
}
