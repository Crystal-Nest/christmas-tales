package it.crystalnest.christmas_tales.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.crystalnest.christmas_tales.karma.Care;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Injects into {@link MobEffect} implementation {@code HealOrHarmMobEffect} to attribute potion healing.
 */
@Mixin(targets = "net.minecraft.world.effect.HealOrHarmMobEffect")
public abstract class HealOrHarmMobEffectMixin {
  /**
   * Wraps the instant health implementation of {@link MobEffect#applyInstantaneousEffect(ServerLevel, Entity, Entity, LivingEntity, int, double)}.<br>
   * Checks actual recovery after the potion resolves.
   *
   * @param serverLevel server dimension.
   * @param source effect source.
   * @param owner source owner.
   * @param mob beneficiary.
   * @param amplification effect strength.
   * @param scale distance factor.
   * @param original vanilla application.
   */
  @WrapMethod(method = "applyInstantaneousEffect")
  private void wrapApplyInstantaneousEffect(ServerLevel serverLevel, Entity source, Entity owner, LivingEntity mob, int amplification, double scale, Operation<Void> original) {
    Care.Snapshot snapshot = owner instanceof ServerPlayer player ? Care.before(player, mob) : null;
    original.call(serverLevel, source, owner, mob, amplification, scale);
    if (snapshot != null) {
      snapshot.finish(true);
    }
  }
}
