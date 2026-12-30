package org.entropyverse.itemguard.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import org.entropyverse.itemguard.ItemGuardClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class CommonSendMixin {
  @Inject(method = "send", at = @At("HEAD"), cancellable = true)
  private void itemguard$packet(Packet<?> packet, CallbackInfo ci) {
    if (!(packet instanceof ServerboundUseItemPacket use)) return;
    var mc = Minecraft.getInstance();
    if (!mc.isSameThread() || mc.player == null || mc.getConnection() != (Object) this) return;
    if (ItemGuardClient.block(
        mc.player.getItemInHand(use.getHand()), use.getHand(), "outbound_use_item")) {
      if (mc.player.isUsingItem() && mc.player.getUsedItemHand() == use.getHand())
        mc.player.stopUsingItem();
      ci.cancel();
    }
  }
}
