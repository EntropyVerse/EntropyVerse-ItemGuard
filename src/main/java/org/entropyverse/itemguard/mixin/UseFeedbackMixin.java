package org.entropyverse.itemguard.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.entropyverse.itemguard.ItemGuardClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Observes an actual new use without changing the existing use result or packet path. */
@Mixin(MultiPlayerGameMode.class)
public abstract class UseFeedbackMixin {
  @Unique private boolean itemguard$alreadyUsing;

  @Inject(method = "useItem", at = @At("HEAD"))
  private void itemguard$beforeUse(
      Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
    itemguard$alreadyUsing = player.isUsingItem();
  }

  @Inject(method = "useItem", at = @At("RETURN"))
  private void itemguard$afterUse(
      Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
    if (player == Minecraft.getInstance().player
        && !itemguard$alreadyUsing
        && cir.getReturnValue().consumesAction()
        && player.isUsingItem()
        && player.getUsedItemHand() == hand) ItemGuardClient.queueSafeUseFeedback(player, hand);
  }
}
