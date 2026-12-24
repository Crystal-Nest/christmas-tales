package it.crystalnest.christmas_tales.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.crystalnest.christmas_tales.karma.Care;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Injects into {@link MobEffect} implementation {@code RegenerationMobEffect} to identify effective healing.
 */
@Mixin(targets = "net.minecraft.world.effect.RegenerationMobEffect")
public abstract class RegenerationMobEffectMixin {
  /**
   * Wraps the regeneration implementation of {@link MobEffect#applyEffectTick(ServerLevel, LivingEntity, int)}.<br>
   * Pays at most once per applied effect.
   *
   * @param level server dimension.
   * @param mob effect target.
   * @param amplification effect strength.
   * @param original vanilla tick.
   * @return the vanilla result.
   */
  @WrapMethod(method = "applyEffectTick")
  private boolean wrapApplyEffectTick(ServerLevel level, LivingEntity mob, int amplification, Operation<Boolean> original) {
    Care.Snapshot snapshot = Care.regenerationTick(mob);
    boolean result = original.call(level, mob, amplification);
    if (snapshot != null) {
      snapshot.finishRegeneration();
    }
    return result;
  }
}
