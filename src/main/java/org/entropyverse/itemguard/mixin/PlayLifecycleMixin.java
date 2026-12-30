package org.entropyverse.itemguard.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.*;
import org.entropyverse.itemguard.ItemGuardClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class PlayLifecycleMixin {
  @Inject(method = "handleConfigurationStart", at = @At("HEAD"))
  private void itemguard$config(ClientboundStartConfigurationPacket packet, CallbackInfo ci) {
    ItemGuardClient.configuration((ClientPacketListener) (Object) this);
  }

  @Inject(method = "handleLogin", at = @At("TAIL"))
  private void itemguard$join(ClientboundLoginPacket packet, CallbackInfo ci) {
    ItemGuardClient.playReady((ClientPacketListener) (Object) this);
  }

  @Inject(method = "handleRespawn", at = @At("HEAD"))
  private void itemguard$respawnStart(ClientboundRespawnPacket packet, CallbackInfo ci) {
    ItemGuardClient.configuration((ClientPacketListener) (Object) this);
  }

  @Inject(method = "handleRespawn", at = @At("TAIL"))
  private void itemguard$respawnEnd(ClientboundRespawnPacket packet, CallbackInfo ci) {
    ItemGuardClient.playReady((ClientPacketListener) (Object) this);
  }

  @Inject(method = "handlePlayerInfoUpdate", at = @At("TAIL"))
  private void itemguard$tab(ClientboundPlayerInfoUpdatePacket packet, CallbackInfo ci) {
    var mc = Minecraft.getInstance();
    if (mc.player != null
        && mc.getConnection() == (Object) this
        && packet.entries().stream().anyMatch(e -> e.profileId().equals(mc.player.getUUID())))
      ItemGuardClient.beforePlayerTick();
  }

  @Inject(method = "handlePlayerInfoRemove", at = @At("TAIL"))
  private void itemguard$remove(ClientboundPlayerInfoRemovePacket packet, CallbackInfo ci) {
    var mc = Minecraft.getInstance();
    if (mc.player != null
        && mc.getConnection() == (Object) this
        && packet.profileIds().contains(mc.player.getUUID())) ItemGuardClient.beforePlayerTick();
  }
}
