package it.crystalnest.christmas_tales.handler;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.block.BlockRegistry;
import it.crystalnest.christmas_tales.client.color.GiftTint;
import it.crystalnest.christmas_tales.client.gui.GiftBoxMouseActions;
import it.crystalnest.christmas_tales.client.model.GiftBoxSelectedItemModel;
import it.crystalnest.christmas_tales.client.model.KrampusModel;
import it.crystalnest.christmas_tales.client.model.ReindeerModel;
import it.crystalnest.christmas_tales.client.model.SantaClausModel;
import it.crystalnest.christmas_tales.client.model.SleighModel;
import it.crystalnest.christmas_tales.client.particle.GiftSparkleProvider;
import it.crystalnest.christmas_tales.client.renderer.KrampusRenderer;
import it.crystalnest.christmas_tales.client.renderer.ReindeerRenderer;
import it.crystalnest.christmas_tales.client.renderer.SantaClausRenderer;
import it.crystalnest.christmas_tales.client.renderer.SleighRenderer;
import it.crystalnest.christmas_tales.entity.EntityTypeRegistry;
import it.crystalnest.christmas_tales.network.handler.GiftClientHandler;
import it.crystalnest.christmas_tales.network.handler.TreeClientHandler;
import it.crystalnest.christmas_tales.network.packet.GiftResultPacket;
import it.crystalnest.christmas_tales.network.packet.RecipientsPacket;
import it.crystalnest.christmas_tales.network.packet.TreePacket;
import it.crystalnest.christmas_tales.particle.ParticleRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

import java.util.List;

/**
 * NeoForge client event handler.
 */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class ClientEventHandler {
  private ClientEventHandler() {}

  /**
   * Registers reindeer geometry for both ages.
   *
   * @param event model layer registration.
   */
  @SubscribeEvent
  public static void handle(EntityRenderersEvent.RegisterLayerDefinitions event) {
    event.registerLayerDefinition(ReindeerModel.ADULT_LAYER, ReindeerModel::createAdultLayer);
    event.registerLayerDefinition(SantaClausModel.LAYER_LOCATION, SantaClausModel::createBodyLayer);
    event.registerLayerDefinition(KrampusModel.LAYER_LOCATION, KrampusModel::createBodyLayer);
    event.registerLayerDefinition(SleighModel.LAYER_LOCATION, SleighModel::createBodyLayer);
    event.registerLayerDefinition(ReindeerModel.FAWN_LAYER, ReindeerModel::createFawnLayer);
  }

  /**
   * Registers entity renderers.
   *
   * @param event renderer registration.
   */
  @SubscribeEvent
  public static void handle(EntityRenderersEvent.RegisterRenderers event) {
    event.registerEntityRenderer(EntityTypeRegistry.REINDEER.get(), ReindeerRenderer::new);
    event.registerEntityRenderer(EntityTypeRegistry.SANTA_CLAUS.get(), SantaClausRenderer::new);
    event.registerEntityRenderer(EntityTypeRegistry.KRAMPUS.get(), KrampusRenderer::new);
    event.registerEntityRenderer(EntityTypeRegistry.THROWN_COAL.get(), ThrownItemRenderer::new);
    event.registerEntityRenderer(EntityTypeRegistry.SLEIGH.get(), SleighRenderer::new);
  }

  /**
   * Registers mouse actions after container initialization.
   *
   * @param event initialized screen.
   */
  @SubscribeEvent
  public static void handle(ScreenEvent.Init.Post event) {
    GiftBoxMouseActions.register(event.getScreen());
  }

  /**
   * Registers the model for the selected item in an open gift box.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(RegisterItemModelsEvent event) {
    event.register(GiftBoxSelectedItemModel.ID, GiftBoxSelectedItemModel.Unbaked.MAP_CODEC);
  }

  /**
   * Registers the delivery particle provider.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(RegisterParticleProvidersEvent event) {
    event.registerSpriteSet(ParticleRegistry.GIFT_SPARKLE.get(), GiftSparkleProvider::new);
  }

  /**
   * Registers the wrapping paper tint.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(RegisterColorHandlersEvent.BlockTintSources event) {
    event.register(List.of(new GiftTint()), BlockRegistry.GIFT.get());
  }

  /**
   * Registers client handlers for gift and tree screens.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(RegisterClientPayloadHandlersEvent event) {
    event.register(RecipientsPacket.TYPE, (packet, _) -> GiftClientHandler.handle(packet));
    event.register(GiftResultPacket.TYPE, (packet, _) -> GiftClientHandler.handle(packet));
    event.register(TreePacket.TYPE, (packet, _) -> TreeClientHandler.handle(packet));
  }

  /**
   * Releases partial recipient lists on disconnect.
   *
   * @param event logout event.
   */
  @SubscribeEvent
  public static void handle(ClientPlayerNetworkEvent.LoggingOut event) {
    GiftClientHandler.clear();
  }
}
