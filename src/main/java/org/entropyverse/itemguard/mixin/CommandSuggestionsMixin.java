package org.entropyverse.itemguard.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import org.entropyverse.itemguard.HiddenDebugSuggestions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Covers both Fabric's local dispatcher and the copied vanilla completion tree. */
@Mixin(value = CommandDispatcher.class, remap = false)
public abstract class CommandSuggestionsMixin {
  @Inject(
      method =
          "getCompletionSuggestions(Lcom/mojang/brigadier/ParseResults;I)Ljava/util/concurrent/CompletableFuture;",
      at = @At("RETURN"),
      cancellable = true,
      remap = false)
  private <S> void itemguard$hideDebug(
      ParseResults<S> parse,
      int cursor,
      CallbackInfoReturnable<CompletableFuture<Suggestions>> cir) {
    String input = parse.getReader().getString();
    if (parse.getContext().getSource() instanceof FabricClientCommandSource
        && HiddenDebugSuggestions.applies(input, cursor)) {
      cir.setReturnValue(
          cir.getReturnValue().thenApply(s -> HiddenDebugSuggestions.filter(input, cursor, s)));
    }
  }
}
