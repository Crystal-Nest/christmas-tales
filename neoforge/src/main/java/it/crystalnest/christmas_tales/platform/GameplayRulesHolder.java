package it.crystalnest.christmas_tales.platform;

import it.crystalnest.christmas_tales.world.rule.GameplayRules;

/**
 * Gameplay rule storage for NeoForge versions without retained reload listeners.
 */
public interface GameplayRulesHolder {
  /**
   * Returns the rules after successful application.
   *
   * @return the validated gameplay rules.
   */
  GameplayRules getGameplayRules();

  /**
   * Associates the validated rules with the incoming resources.
   *
   * @param rules complete rule set.
   */
  void setGameplayRules(GameplayRules rules);
}
