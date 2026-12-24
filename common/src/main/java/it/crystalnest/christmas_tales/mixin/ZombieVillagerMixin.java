package it.crystalnest.christmas_tales.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import it.crystalnest.christmas_tales.karma.Karma;
import it.crystalnest.christmas_tales.karma.Village;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/**
 * Injects into {@link ZombieVillager} to attribute completed cures to their initiator.
 */
@Mixin(ZombieVillager.class)
public abstract class ZombieVillagerMixin {
  /**
   * Shadowed {@link ZombieVillager#conversionStarter}.<br>
   * Player who used the golden apple, or {@code null} if the cure has no player.
   */
  @Shadow
  private UUID conversionStarter;

  /**
   * Injects at the end of the method {@link ZombieVillager#startConverting(UUID, int)}.<br>
   * Prevents Creative cures from earning credit through a logout.
   *
   * @param player initiating player ID.
   * @param time ticks remaining.
   * @param ci callback information.
   */
  @Inject(method = "startConverting", at = @At("TAIL"))
  private void onStartConverting(UUID player, int time, CallbackInfo ci) {
    ZombieVillager zombie = (ZombieVillager) (Object) this;
    if (player != null && zombie.level() instanceof ServerLevel level && level.getServer().getPlayerList().getPlayer(player) instanceof ServerPlayer starter && !Karma.counts(starter)) {
      zombie.addTag(Village.CURED);
    }
  }

  /**
   * Observes the result of {@code convertTo} inside the method {@link ZombieVillager#finishConversion(ServerLevel)}.<br>
   * Tags the successful result so reinfection cannot generate another reward.
   *
   * @param original resulting mob, possibly {@code null}.
   * @param level server dimension.
   * @return the unchanged result.
   */
  @ModifyExpressionValue(method = "finishConversion", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/zombie/ZombieVillager;convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;"))
  private Mob modifyConvertTo(Mob original, ServerLevel level) {
    if (original instanceof Villager villager) {
      Village.cure(level, villager, conversionStarter);
    }
    return original;
  }
}
