package it.crystalnest.christmas_tales.handler;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.command.KarmaCommand;
import it.crystalnest.christmas_tales.entity.EntityTypeRegistry;
import it.crystalnest.christmas_tales.entity.Krampus;
import it.crystalnest.christmas_tales.entity.Reindeer;
import it.crystalnest.christmas_tales.entity.SantaClaus;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import it.crystalnest.christmas_tales.network.handler.GiftHandler;
import it.crystalnest.christmas_tales.network.handler.TreeHandler;
import it.crystalnest.christmas_tales.network.packet.GiftResultPacket;
import it.crystalnest.christmas_tales.network.packet.RecipientsPacket;
import it.crystalnest.christmas_tales.network.packet.SignGiftPacket;
import it.crystalnest.christmas_tales.network.packet.TreeActionPacket;
import it.crystalnest.christmas_tales.network.packet.TreePacket;
import it.crystalnest.christmas_tales.platform.GameplayRulesHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Common NeoForge event handlers.
 */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class CommonEventHandler {
  private CommonEventHandler() {}

  /**
   * Registers base attributes for living entities.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(EntityAttributeCreationEvent event) {
    event.put(EntityTypeRegistry.REINDEER.get(), Reindeer.createAttributes().build());
    event.put(EntityTypeRegistry.SANTA_CLAUS.get(), SantaClaus.createAttributes().build());
    event.put(EntityTypeRegistry.KRAMPUS.get(), Krampus.createAttributes().build());
  }

  /**
   * Registers ground and light requirements for natural spawning.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(RegisterSpawnPlacementsEvent event) {
    event.register(EntityTypeRegistry.REINDEER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Reindeer::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
  }

  /**
   * Adds items to their creative inventory tabs.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(BuildCreativeModeTabContentsEvent event) {
    if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
      event.accept(ItemRegistry.GIFT_BOX.get());
      event.accept(ItemRegistry.TOPPER.get());
    } else if (event.getTabKey().equals(CreativeModeTabs.FOOD_AND_DRINKS)) {
      event.accept(ItemRegistry.VENISON.get());
      event.accept(ItemRegistry.COOKED_VENISON.get());
    } else if (event.getTabKey().equals(CreativeModeTabs.SPAWN_EGGS)) {
      event.accept(ItemRegistry.REINDEER_SPAWN_EGG.get());
    }
  }

  /**
   * Registers gift and tree payloads and their server handlers.
   *
   * @param event registration event.
   */
  @SubscribeEvent
  public static void handle(RegisterPayloadHandlersEvent event) {
    PayloadRegistrar registrar = event.registrar("1");
    registrar.playToClient(RecipientsPacket.TYPE, RecipientsPacket.CODEC);
    registrar.playToClient(GiftResultPacket.TYPE, GiftResultPacket.CODEC);
    registrar.playToClient(TreePacket.TYPE, TreePacket.CODEC);
    registrar.playToServer(SignGiftPacket.TYPE, SignGiftPacket.CODEC, (packet, context) -> GiftHandler.handle((ServerPlayer) context.player(), packet));
    registrar.playToServer(TreeActionPacket.TYPE, TreeActionPacket.CODEC, (packet, context) -> TreeHandler.handle((ServerPlayer) context.player(), packet));
  }

  /**
   * Registers the gameplay listener for the incoming registry context.
   *
   * @param event server reload listener registration.
   */
  @SubscribeEvent
  public static void handle(AddServerReloadListenersEvent event) {
    event.addListener(GameplayReloadListener.ID, new NeoForgeGameplayReloadListener(event.getRegistryAccess(), (GameplayRulesHolder) event.getServerResources()));
  }

  /**
   * Registers the administrative commands.
   *
   * @param event command registration event.
   */
  @SubscribeEvent
  public static void handle(RegisterCommandsEvent event) {
    KarmaCommand.register(event.getDispatcher());
  }

  /**
   * Runs the common calendar handler after the server tick.
   *
   * @param event completed server tick.
   */
  @SubscribeEvent
  public static void handle(ServerTickEvent.Post event) {
    ServerTickHandler.handle(event.getServer());
  }
}
