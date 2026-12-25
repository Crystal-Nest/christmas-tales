package it.crystalnest.christmas_tales.handler;

import it.crystalnest.christmas_tales.platform.GameplayRulesHolder;
import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import net.minecraft.core.HolderLookup;

/**
 * Gameplay listener for the incoming NeoForge server resources.
 */
public final class NeoForgeGameplayReloadListener extends GameplayReloadListener {
  /**
   * Rule storage for this reload.
   */
  private final GameplayRulesHolder holder;

  /**
   * @param registries registry lookup for this reload.
   * @param holder incoming server resources.
   */
  public NeoForgeGameplayReloadListener(HolderLookup.Provider registries, GameplayRulesHolder holder) {
    super(registries);
    this.holder = holder;
  }

  @Override
  protected void apply(GameplayRules snapshot, SharedState state) {
    holder.setGameplayRules(snapshot);
  }
}
