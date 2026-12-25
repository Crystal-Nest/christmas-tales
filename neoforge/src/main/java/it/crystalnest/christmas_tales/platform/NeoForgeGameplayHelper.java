package it.crystalnest.christmas_tales.platform;

import it.crystalnest.christmas_tales.handler.NeoForgeGameplayReloadListener;
import it.crystalnest.christmas_tales.platform.services.GameplayHelper;
import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import net.minecraft.server.MinecraftServer;

/**
 * NeoForge gameplay rule access.
 */
public final class NeoForgeGameplayHelper implements GameplayHelper {
  @Override
  public GameplayRules getRules(MinecraftServer server) {
    return server.getServerResources().managers().getListener(NeoForgeGameplayReloadListener.KEY).getRules();
  }
}
