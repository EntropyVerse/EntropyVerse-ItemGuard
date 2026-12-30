package org.entropyverse.itemguard.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.entropyverse.itemguard.ItemGuardClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class UseItemMixin {
  @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
  private void itemguard$use(
      Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
    if (player == Minecraft.getInstance().player
        && ItemGuardClient.block(player.getItemInHand(hand), hand, "use_item"))
      cir.setReturnValue(
          InteractionResult.PASS); // Skip this item's use; vanilla may still try the other hand.
  }
}
