package it.crystalnest.christmas_tales.mixin;

import it.crystalnest.christmas_tales.karma.Karma;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import net.minecraft.advancements.criterion.BredAnimalsTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects into {@link BredAnimalsTrigger} to track successful births.
 */
@Mixin(BredAnimalsTrigger.class)
public abstract class BredAnimalsTriggerMixin {
  /**
   * Injects at the end of the method {@link BredAnimalsTrigger#trigger(ServerPlayer, Animal, Animal, AgeableMob)}.<br>
   * Awards the responsible player independently of advancement completion.
   *
   * @param player responsible player.
   * @param parent animal initiating the breeding.
   * @param partner other parent.
   * @param child newborn, or {@code null} if there is none.
   * @param ci callback information.
   */
  @Inject(method = "trigger", at = @At("TAIL"))
  private void onTrigger(ServerPlayer player, Animal parent, Animal partner, AgeableMob child, CallbackInfo ci) {
    if (child != null) {
      Karma.award(player, KarmaAction.BREED);
    }
  }
}
