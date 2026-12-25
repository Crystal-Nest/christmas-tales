package it.crystalnest.christmas_tales.handler;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.platform.Services;
import it.crystalnest.christmas_tales.world.rule.EncounterRules;
import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import it.crystalnest.christmas_tales.world.rule.GiftBands;
import it.crystalnest.christmas_tales.world.rule.GiftCatalog;
import it.crystalnest.christmas_tales.world.rule.KarmaRules;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.StrictJsonParser;
import org.jspecify.annotations.NonNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Reload listener for gameplay rules.
 */
public abstract class GameplayReloadListener implements PreparableReloadListener {
  /**
   * Listener identifier shared by both loaders.
   */
  public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "gameplay");

  /**
   * Registry context of the incoming data packs.
   */
  private final DynamicOps<JsonElement> ops;

  /**
   * @param registries registry lookup for this reload.
   */
  protected GameplayReloadListener(HolderLookup.Provider registries) {
    ops = registries.createSerializationContext(JsonOps.INSTANCE);
  }

  /**
   * Returns the active gameplay rules.
   *
   * @param server active server.
   * @return the complete rule set.
   */
  public static GameplayRules get(MinecraftServer server) {
    return Services.GAMEPLAY.getRules(server);
  }

  @Override
  public final @NonNull CompletableFuture<Void> reload(@NonNull SharedState state, @NonNull Executor preparationExecutor, @NonNull PreparationBarrier barrier, @NonNull Executor applyExecutor) {
    return CompletableFuture.supplyAsync(() -> prepare(state.resourceManager()), preparationExecutor)
      .thenCompose(barrier::wait)
      .thenAcceptAsync(snapshot -> apply(snapshot, state), applyExecutor);
  }

  /**
   * Stores the validated rules with the incoming server resources.
   *
   * @param snapshot complete rule set.
   * @param state shared state of this reload.
   */
  protected abstract void apply(GameplayRules snapshot, SharedState state);

  /**
   * Reads all gameplay files and resolves the catalogs referenced by the gift bands.
   *
   * @param manager incoming resources.
   * @return the complete rule set.
   */
  private GameplayRules prepare(ResourceManager manager) {
    KarmaRules karma = read(manager, "karma", KarmaRules.CODEC);
    EncounterRules encounters = read(manager, "encounters", EncounterRules.CODEC);
    GiftBands bands = read(manager, "bands", GiftBands.CODEC);
    Map<String, GiftCatalog> catalogs = new HashMap<>();
    for (GiftBands.Band band : bands.bands()) {
      catalogs.computeIfAbsent(band.name(), name -> read(manager, "gifts/" + name, GiftCatalog.CODEC));
    }
    return new GameplayRules(karma, encounters, bands, Map.copyOf(catalogs));
  }

  /**
   * Reads and validates the highest priority resource.
   *
   * @param manager incoming resources.
   * @param path path relative to the gameplay directory without extension.
   * @param codec resource schema.
   * @param <T> decoded type.
   * @return the validated resource.
   * @throws IllegalStateException if the resource is missing, unreadable or invalid.
   */
  private <T> T read(ResourceManager manager, String path, Codec<T> codec) {
    Identifier file = ID.withSuffix("/" + path + ".json");
    Resource resource = manager.getResource(file).orElseThrow(() -> new IllegalStateException("Missing " + file));
    try (BufferedReader reader = resource.openAsReader()) {
      return codec.parse(ops, StrictJsonParser.parse(reader)).getOrThrow();
    } catch (IOException | RuntimeException exception) {
      throw new IllegalStateException("Cannot load " + file + " from " + resource.sourcePackId() + ": " + exception.getMessage(), exception);
    }
  }
}
