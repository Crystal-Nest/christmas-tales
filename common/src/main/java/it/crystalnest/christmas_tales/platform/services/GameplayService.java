package it.crystalnest.christmas_tales.platform.services;

import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import net.minecraft.server.MinecraftServer;

/**
 * Access to the gameplay rules owned by the active server resources.
 */
public interface GameplayService {
  /**
   * Returns the rules from the last successful data pack load.
   *
   * @param server active server.
   * @return the active gameplay rules.
   */
  GameplayRules getRules(MinecraftServer server);
}
