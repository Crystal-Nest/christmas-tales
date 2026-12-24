package it.crystalnest.christmas_tales;

import it.crystalnest.christmas_tales.block.BlockRegistry;
import it.crystalnest.christmas_tales.block.entity.BlockEntityRegistry;
import it.crystalnest.christmas_tales.entity.EntityTypeRegistry;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import it.crystalnest.christmas_tales.item.component.DataComponentRegistry;
import it.crystalnest.christmas_tales.particle.ParticleRegistry;
import it.crystalnest.christmas_tales.recipe.RecipeSerializerRegistry;
import it.crystalnest.christmas_tales.sound.SoundRegistry;
import org.jetbrains.annotations.ApiStatus;

/**
 * Common mod loader.
 */
@ApiStatus.Internal
public final class CommonModLoader {
  private CommonModLoader() {}

  /**
   * Registers common mod content.
   */
  public static void init() {
    DataComponentRegistry.register();
    SoundRegistry.register();
    ParticleRegistry.register();
    BlockRegistry.register();
    BlockEntityRegistry.register();
    EntityTypeRegistry.register();
    ItemRegistry.register();
    RecipeSerializerRegistry.register();
  }
}
