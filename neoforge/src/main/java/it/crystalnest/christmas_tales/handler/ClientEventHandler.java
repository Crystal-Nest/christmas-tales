package it.crystalnest.christmas_tales.handler;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.block.BlockRegistry;
import it.crystalnest.christmas_tales.client.ClientRegistry;
import it.crystalnest.christmas_tales.client.color.GiftTint;
import it.crystalnest.christmas_tales.client.model.KrampusModel;
import it.crystalnest.christmas_tales.client.model.ReindeerModel;
import it.crystalnest.christmas_tales.client.model.SantaClausModel;
import it.crystalnest.christmas_tales.client.model.SleighModel;
import it.crystalnest.christmas_tales.client.particle.GiftSparkleProvider;
import it.crystalnest.christmas_tales.network.handler.GiftClientHandler;
import it.crystalnest.christmas_tales.network.handler.TreeClientHandler;
import it.crystalnest.christmas_tales.network.packet.GiftResultPacket;
import it.crystalnest.christmas_tales.network.packet.RecipientsPacket;
import it.crystalnest.christmas_tales.network.packet.TreePacket;
import it.crystalnest.christmas_tales.particle.ParticleRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.registries.NewClientRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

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
   * Registers client entries before the client registries are populated.
   *
   * @param event client registry event.
   */
  @SubscribeEvent
  public static void handle(NewClientRegistryEvent event) {
    ClientRegistry.register();
  }

  /**
   * Registers the delivery particle provider after the particle type is bound.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(RegisterEvent event) {
    event.register(
      ClientRegistries.PARTICLE_PROVIDER,
      registry -> registry.register(ParticleRegistry.GIFT_SPARKLE.key().identifier(), ParticleResources.instantiateSpriteParticleRegistration(ParticleRegistry.GIFT_SPARKLE.get(), GiftSparkleProvider::new))
    );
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
