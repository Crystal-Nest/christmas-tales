package it.crystalnest.christmas_tales.handler;

import it.crystalnest.christmas_tales.platform.FabricGameplayService;
import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import net.fabricmc.fabric.api.resource.v1.DataResourceLoader;
import net.minecraft.core.HolderLookup;

/**
 * Gameplay listener for the Fabric data resource store.
 */
public final class FabricGameplayReloadListener extends GameplayReloadListener {
  /**
   * @param registries registry lookup for this reload.
   */
  public FabricGameplayReloadListener(HolderLookup.Provider registries) {
    super(registries);
  }

  @Override
  protected void apply(GameplayRules snapshot, SharedState state) {
    state.get(DataResourceLoader.DATA_RESOURCE_STORE_KEY).put(FabricGameplayService.RULES, snapshot);
  }
}
