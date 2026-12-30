package org.entropyverse.itemguard.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.entropyverse.itemguard.ItemGuardClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class PlayerTickMixin {
  @Inject(method = "tick", at = @At("HEAD"))
  private void itemguard$continuedUse(CallbackInfo ci) {
    ItemGuardClient.beforePlayerTick();
  }
}
