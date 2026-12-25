package it.crystalnest.christmas_tales.platform;

import it.crystalnest.christmas_tales.platform.services.GameplayHelper;
import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import net.fabricmc.fabric.api.resource.v1.DataResourceStore;
import net.minecraft.server.MinecraftServer;

/**
 * Fabric gameplay rule access.
 */
public final class FabricGameplayHelper implements GameplayHelper {
  /**
   * Gameplay rules in the server data resource store.
   */
  public static final DataResourceStore.Key<GameplayRules> RULES = new DataResourceStore.Key<>();

  @Override
  public GameplayRules getRules(MinecraftServer server) {
    return ((DataResourceStore) server).getOrThrow(RULES);
  }
}
