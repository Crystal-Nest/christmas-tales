package it.crystalnest.christmas_tales;

import it.crystalnest.christmas_tales.command.KarmaCommand;
import it.crystalnest.christmas_tales.entity.EntityTypeRegistry;
import it.crystalnest.christmas_tales.entity.Krampus;
import it.crystalnest.christmas_tales.entity.Reindeer;
import it.crystalnest.christmas_tales.entity.SantaClaus;
import it.crystalnest.christmas_tales.handler.FabricGameplayReloadListener;
import it.crystalnest.christmas_tales.handler.ServerTickHandler;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import it.crystalnest.christmas_tales.network.handler.GiftHandler;
import it.crystalnest.christmas_tales.network.handler.TreeHandler;
import it.crystalnest.christmas_tales.network.packet.GiftResultPacket;
import it.crystalnest.christmas_tales.network.packet.RecipientsPacket;
import it.crystalnest.christmas_tales.network.packet.SignGiftPacket;
import it.crystalnest.christmas_tales.network.packet.TreeActionPacket;
import it.crystalnest.christmas_tales.network.packet.TreePacket;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.resource.v1.DataResourceLoader;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.ApiStatus;

/**
 * Mod loader.
 */
@ApiStatus.Internal
public final class ModLoader implements ModInitializer {
  @Override
  public void onInitialize() {
    CommonModLoader.init();
    CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> KarmaCommand.register(dispatcher));
    FabricDefaultAttributeRegistry.register(EntityTypeRegistry.REINDEER.get(), Reindeer.createAttributes());
    FabricDefaultAttributeRegistry.register(EntityTypeRegistry.SANTA_CLAUS.get(), SantaClaus.createAttributes());
    FabricDefaultAttributeRegistry.register(EntityTypeRegistry.KRAMPUS.get(), Krampus.createAttributes());
    SpawnPlacements.register(EntityTypeRegistry.REINDEER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Reindeer::canSpawn);
    BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SNOWY_TAIGA), MobCategory.CREATURE, EntityTypeRegistry.REINDEER.get(), 8, 2, 4);
    BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.SNOWY_PLAINS), MobCategory.CREATURE, EntityTypeRegistry.REINDEER.get(), 4, 2, 3);
    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
      entries.accept(ItemRegistry.VENISON.get());
      entries.accept(ItemRegistry.COOKED_VENISON.get());
    });
    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> entries.accept(ItemRegistry.REINDEER_SPAWN_EGG.get()));
    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
      entries.accept(ItemRegistry.GIFT_BOX.get());
      entries.accept(ItemRegistry.TOPPER.get());
    });
    PayloadTypeRegistry.clientboundPlay().register(RecipientsPacket.TYPE, RecipientsPacket.CODEC);
    PayloadTypeRegistry.clientboundPlay().register(GiftResultPacket.TYPE, GiftResultPacket.CODEC);
    PayloadTypeRegistry.clientboundPlay().register(TreePacket.TYPE, TreePacket.CODEC);
    PayloadTypeRegistry.serverboundPlay().register(SignGiftPacket.TYPE, SignGiftPacket.CODEC);
    PayloadTypeRegistry.serverboundPlay().register(TreeActionPacket.TYPE, TreeActionPacket.CODEC);
    ServerPlayNetworking.registerGlobalReceiver(SignGiftPacket.TYPE, (packet, context) -> GiftHandler.handle(context.player(), packet));
    ServerPlayNetworking.registerGlobalReceiver(TreeActionPacket.TYPE, (packet, context) -> TreeHandler.handle(context.player(), packet));
    DataResourceLoader.get().registerReloadListener(FabricGameplayReloadListener.ID, FabricGameplayReloadListener::new);
    ServerTickEvents.END_SERVER_TICK.register(ServerTickHandler::handle);
  }
}
