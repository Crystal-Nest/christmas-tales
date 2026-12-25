package it.crystalnest.christmas_tales.mixin;

import it.crystalnest.christmas_tales.platform.GameplayRulesHolder;
import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import net.minecraft.server.ReloadableServerResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Injects into {@link ReloadableServerResources} to retain gameplay rules across resource manager replacement during world creation.
 */
@Mixin(ReloadableServerResources.class)
public abstract class ReloadableServerResourcesMixin implements GameplayRulesHolder {
  /**
   * Validated rules for this reload.
   */
  @Unique
  private GameplayRules gameplayRules;

  @Override
  public GameplayRules getGameplayRules() {
    return gameplayRules;
  }

  @Override
  public void setGameplayRules(GameplayRules rules) {
    gameplayRules = rules;
  }
}
