package it.crystalnest.christmas_tales.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.crystalnest.christmas_tales.karma.Care;
import it.crystalnest.christmas_tales.karma.Combat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Injects into {@link LivingEntity} to track successful damage and recovery.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
  /**
   * Wraps the method {@link LivingEntity#hurtServer(ServerLevel, DamageSource, float)}.<br>
   * Records only accepted hits that consume health or absorption. Kill attribution runs separately.
   *
   * @param level server dimension.
   * @param source damage source.
   * @param damage requested damage.
   * @param original original damage operation.
   * @return the original result.
   */
  @WrapMethod(method = "hurtServer")
  private boolean wrapHurtServer(ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
    LivingEntity victim = (LivingEntity) (Object) this;
    float health = victim.getHealth();
    float absorption = victim.getAbsorptionAmount();
    boolean accepted = original.call(level, source, damage);
    if (accepted && damage > 0 && (victim.getHealth() < health || victim.getAbsorptionAmount() < absorption)) {
      Combat.hit(victim, source);
    }
    return accepted;
  }

  /**
   * Injects at the end of the method {@link LivingEntity#heal(float)}.<br>
   * Clears injury history once all missing health has been restored.
   *
   * @param heal requested healing.
   * @param ci callback information.
   */
  @Inject(method = "heal", at = @At("TAIL"))
  private void onHeal(float heal, CallbackInfo ci) {
    Care.recovered((LivingEntity) (Object) this);
  }

  /**
   * Injects at the return of the method {@link LivingEntity#addEffect(MobEffectInstance, Entity)}.<br>
   * Remembers the owner of the last accepted regeneration effect.
   *
   * @param newEffect attempted effect.
   * @param source effect origin, possibly {@code null}.
   * @param cir return callback.
   */
  @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"))
  private void onAddEffect(MobEffectInstance newEffect, Entity source, CallbackInfoReturnable<Boolean> cir) {
    if (cir.getReturnValueZ() && newEffect.is(MobEffects.REGENERATION)) {
      Care.regeneration((LivingEntity) (Object) this, source);
    }
  }
}
