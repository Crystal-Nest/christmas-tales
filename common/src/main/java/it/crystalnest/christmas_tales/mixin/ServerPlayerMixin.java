package it.crystalnest.christmas_tales.mixin;

import it.crystalnest.christmas_tales.karma.Combat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects into {@link ServerPlayer} to evaluate credited kills.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
  /**
   * Injects at the end of the method {@link ServerPlayer#awardKillScore(Entity, DamageSource)}.<br>
   * Resolves the final action and any applicable fire or repeat modifiers.
   *
   * @param victim killed entity.
   * @param killingBlow final damage source.
   * @param ci callback information.
   */
  @Inject(method = "awardKillScore", at = @At("TAIL"))
  private void onAwardKillScore(Entity victim, DamageSource killingBlow, CallbackInfo ci) {
    Combat.killed((ServerPlayer) (Object) this, victim, killingBlow);
  }
}
