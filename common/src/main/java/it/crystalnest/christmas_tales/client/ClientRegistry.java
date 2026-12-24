package it.crystalnest.christmas_tales.client;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.client.model.GiftBoxSelectedItemModel;
import it.crystalnest.christmas_tales.client.renderer.KrampusRenderer;
import it.crystalnest.christmas_tales.client.renderer.ReindeerRenderer;
import it.crystalnest.christmas_tales.client.renderer.SantaClausRenderer;
import it.crystalnest.christmas_tales.client.renderer.SleighRenderer;
import it.crystalnest.christmas_tales.entity.EntityTypeRegistry;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import it.crystalnest.cobweb.api.registry.client.CobwebClientRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

/**
 * Client registry for entity renderers and item model types.
 */
public final class ClientRegistry {
  private ClientRegistry() {}

  /**
   * Registers the renderers and the selected item model for open gift boxes.
   */
  public static void register() {
    var renderers = CobwebClientRegistry.ofEntityRenderers(Constants.MOD_ID);
    renderers.registerRenderer(EntityTypeRegistry.REINDEER, ReindeerRenderer::new);
    renderers.registerRenderer(EntityTypeRegistry.SANTA_CLAUS, SantaClausRenderer::new);
    renderers.registerRenderer(EntityTypeRegistry.KRAMPUS, KrampusRenderer::new);
    renderers.registerRenderer(EntityTypeRegistry.THROWN_COAL, ThrownItemRenderer::new);
    renderers.registerRenderer(EntityTypeRegistry.SLEIGH, SleighRenderer::new);
    CobwebRegistry.of(ClientRegistries.ITEM_MODEL_TYPE, Constants.MOD_ID).register(GiftBoxSelectedItemModel.ID.getPath(), () -> GiftBoxSelectedItemModel.Unbaked.MAP_CODEC);
  }
}
