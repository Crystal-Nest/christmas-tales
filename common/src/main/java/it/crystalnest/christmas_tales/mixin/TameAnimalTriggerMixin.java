package it.crystalnest.christmas_tales.mixin;

import it.crystalnest.christmas_tales.karma.Karma;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import net.minecraft.advancements.criterion.TameAnimalTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects into {@link TameAnimalTrigger} to track the completion of taming.
 */
@Mixin(TameAnimalTrigger.class)
public abstract class TameAnimalTriggerMixin {
  /**
   * Injects at the end of the method {@link TameAnimalTrigger#trigger(ServerPlayer, Animal)}.<br>
   * Awards the responsible player independently of advancement completion.
   *
   * @param player responsible player.
   * @param animal newly tamed animal.
   * @param ci callback information.
   */
  @Inject(method = "trigger", at = @At("TAIL"))
  private void onTrigger(ServerPlayer player, Animal animal, CallbackInfo ci) {
    Karma.award(player, KarmaAction.TAME);
  }
}
