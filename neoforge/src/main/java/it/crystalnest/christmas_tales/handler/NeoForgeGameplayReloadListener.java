package it.crystalnest.christmas_tales.handler;

import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.resource.ListenerKey;

/**
 * Gameplay listener retained by the incoming NeoForge server resources.
 */
public final class NeoForgeGameplayReloadListener extends GameplayReloadListener {
  /**
   * Listener key for the active gameplay rules.
   */
  public static final ListenerKey<NeoForgeGameplayReloadListener> KEY = ListenerKey.create(ID);

  /**
   * Validated rules for this reload.
   */
  private GameplayRules rules;

  /**
   * @param registries registry lookup for this reload.
   */
  public NeoForgeGameplayReloadListener(HolderLookup.Provider registries) {
    super(registries);
  }

  @Override
  protected void apply(GameplayRules snapshot, SharedState state) {
    rules = snapshot;
  }

  /**
   * Returns the rules after successful application.
   *
   * @return the validated gameplay rules.
   */
  public GameplayRules getRules() {
    return rules;
  }
}
