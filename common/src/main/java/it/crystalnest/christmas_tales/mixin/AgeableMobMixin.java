package it.crystalnest.christmas_tales.mixin;

import it.crystalnest.christmas_tales.karma.Care;
import net.minecraft.world.entity.AgeableMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects into {@link AgeableMob} to credit feeding at the transition to adulthood.
 */
@Mixin(AgeableMob.class)
public abstract class AgeableMobMixin {
  /**
   * Injects at the end of the method {@link AgeableMob#setAge(int)}.<br>
   * Applies the last feeding attribution when a juvenile reaches age zero.
   *
   * @param newAge updated age in ticks.
   * @param ci callback information.
   */
  @Inject(method = "setAge", at = @At("TAIL"))
  private void onSetAge(int newAge, CallbackInfo ci) {
    if (newAge == 0) {
      Care.adulthood((AgeableMob) (Object) this);
    }
  }
}
