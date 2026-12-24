package it.crystalnest.christmas_tales;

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
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemModels;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

/**
 * Client mod loader.
 */
@ApiStatus.Internal
public final class ClientModLoader implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ModelLayerRegistry.registerModelLayer(ReindeerModel.ADULT_LAYER, ReindeerModel::createAdultLayer);
    ModelLayerRegistry.registerModelLayer(SantaClausModel.LAYER_LOCATION, SantaClausModel::createBodyLayer);
    ModelLayerRegistry.registerModelLayer(KrampusModel.LAYER_LOCATION, KrampusModel::createBodyLayer);
    ModelLayerRegistry.registerModelLayer(SleighModel.LAYER_LOCATION, SleighModel::createBodyLayer);
    ModelLayerRegistry.registerModelLayer(ReindeerModel.FAWN_LAYER, ReindeerModel::createFawnLayer);
    EntityRenderers.register(EntityTypeRegistry.REINDEER.get(), ReindeerRenderer::new);
    EntityRenderers.register(EntityTypeRegistry.SANTA_CLAUS.get(), SantaClausRenderer::new);
    EntityRenderers.register(EntityTypeRegistry.KRAMPUS.get(), KrampusRenderer::new);
    EntityRenderers.register(EntityTypeRegistry.THROWN_COAL.get(), ThrownItemRenderer::new);
    EntityRenderers.register(EntityTypeRegistry.SLEIGH.get(), SleighRenderer::new);
    ItemModels.ID_MAPPER.put(GiftBoxSelectedItemModel.ID, GiftBoxSelectedItemModel.Unbaked.MAP_CODEC);
    ScreenEvents.AFTER_INIT.register((_, screen, _, _) -> GiftBoxMouseActions.register(screen));
    ParticleProviderRegistry.getInstance().register(ParticleRegistry.GIFT_SPARKLE.get(), GiftSparkleProvider::new);
    BlockColorRegistry.register(List.of(new GiftTint()), BlockRegistry.GIFT.get());
    ClientPlayNetworking.registerGlobalReceiver(RecipientsPacket.TYPE, (packet, _) -> GiftClientHandler.handle(packet));
    ClientPlayNetworking.registerGlobalReceiver(GiftResultPacket.TYPE, (packet, _) -> GiftClientHandler.handle(packet));
    ClientPlayNetworking.registerGlobalReceiver(TreePacket.TYPE, (packet, _) -> TreeClientHandler.handle(packet));
    ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> GiftClientHandler.clear());
  }
}
