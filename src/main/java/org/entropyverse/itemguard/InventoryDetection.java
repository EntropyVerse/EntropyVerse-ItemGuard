package org.entropyverse.itemguard;

import java.util.*;
import java.util.function.IntFunction;
import net.minecraft.world.item.ItemStack;

/**
 * On-demand scan of precisely 36 storage/hotbar slots and the offhand, never containers or armor.
 */
public final class InventoryDetection {
  public record Slot(int index, int count) {} // 0..8 hotbar; 9..35 storage; 40 offhand

  public record Result(int apples, List<Slot> appleSlots, int cod, List<Slot> codSlots) {}

  private InventoryDetection() {}

  public static Result scan(IntFunction<ItemStack> slots, ItemStack offhand) {
    List<Slot> apples = new ArrayList<>(), cod = new ArrayList<>();
    for (int i = 0; i < 36; i++) inspect(slots.apply(i), i, apples, cod);
    inspect(offhand, 40, apples, cod);
    return new Result(
        apples.stream().mapToInt(Slot::count).sum(),
        List.copyOf(apples),
        cod.stream().mapToInt(Slot::count).sum(),
        List.copyOf(cod));
  }

  private static void inspect(ItemStack stack, int slot, List<Slot> apples, List<Slot> cod) {
    ItemMatcher.Kind kind = ItemMatcher.classify(stack);
    if (kind == ItemMatcher.Kind.SPECIAL_APPLE) apples.add(new Slot(slot, stack.getCount()));
    if (kind == ItemMatcher.Kind.DEBUG_COD) cod.add(new Slot(slot, stack.getCount()));
  }
}
