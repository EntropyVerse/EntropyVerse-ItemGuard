package org.entropyverse.itemguard;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The only item matcher, also used by the explicit inventory query. Never mutates a stack. */
public final class ItemMatcher {
  public static final String SPECIAL_TYPE = "Gilded_Christmas_Apple";

  public enum Kind {
    NONE,
    SPECIAL_APPLE,
    DEBUG_COD
  }

  private ItemMatcher() {}

  public static Kind classify(ItemStack stack) {
    if (stack == null || stack.isEmpty()) return Kind.NONE;
    if (stack.is(Items.COOKED_COD)) return Kind.DEBUG_COD;
    if (!stack.is(Items.ENCHANTED_GOLDEN_APPLE)) return Kind.NONE;
    var custom = stack.get(DataComponents.CUSTOM_DATA);
    if (custom == null) return Kind.NONE;
    // CustomData only exposes a defensive NBT copy. Do not modify the copy or the actual stack.
    CompoundTag values = custom.copyTag().getCompoundOrEmpty("PublicBukkitValues");
    return SPECIAL_TYPE.equals(values.getStringOr("mythicmobs:type", ""))
        ? Kind.SPECIAL_APPLE
        : Kind.NONE;
  }
}
