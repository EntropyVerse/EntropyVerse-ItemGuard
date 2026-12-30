package org.entropyverse.itemguard;

import com.google.gson.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.*;

/** Only the master switch persists. Debug is deliberately absent from the config schema. */
public final class ProtectionConfig implements AutoCloseable {
  private final Path path;
  private final ExecutorService writer =
      Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "ItemGuard-config");
            t.setDaemon(true);
            return t;
          });
  private volatile boolean enabled = true;
  private String loadWarning;

  public ProtectionConfig(Path path) {
    this.path = path;
    if (!Files.exists(path)) return;
    try {
      if (Files.size(path) > 4096) throw new IOException("Config exceeds 4096 bytes");
      JsonObject json =
          JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
      JsonElement value = json.get("enabled");
      if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean())
        throw new IOException("Invalid enabled flag");
      enabled = value.getAsBoolean();
    } catch (Exception ex) {
      loadWarning = ex.getClass().getSimpleName();
    }
  }

  public boolean enabled() {
    return enabled;
  }

  public String loadWarning() {
    return loadWarning;
  }

  public CompletableFuture<Void> setEnabled(boolean requested) {
    enabled = requested;
    return CompletableFuture.runAsync(
        () -> {
          try {
            Files.createDirectories(path.getParent());
            Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
            Files.writeString(
                tmp,
                "{\n  \"schemaVersion\": 1,\n  \"enabled\": " + requested + "\n}\n",
                StandardCharsets.UTF_8);
            try {
              Files.move(
                  tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
              Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
          } catch (IOException ex) {
            throw new CompletionException(ex);
          }
        },
        writer);
  }

  @Override
  public void close() {
    writer.shutdown();
  }

  public boolean await(long seconds) throws InterruptedException {
    return writer.awaitTermination(seconds, TimeUnit.SECONDS);
  }
}
