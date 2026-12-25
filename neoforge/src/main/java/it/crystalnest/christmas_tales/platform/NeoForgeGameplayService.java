package it.crystalnest.christmas_tales.platform;

import it.crystalnest.christmas_tales.handler.NeoForgeGameplayReloadListener;
import it.crystalnest.christmas_tales.platform.services.GameplayService;
import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import net.minecraft.server.MinecraftServer;

/**
 * NeoForge gameplay rule access.
 */
public final class NeoForgeGameplayService implements GameplayService {
  @Override
  public GameplayRules getRules(MinecraftServer server) {
    return server.getServerResources().managers().getListener(NeoForgeGameplayReloadListener.KEY).getRules();
  }
}
