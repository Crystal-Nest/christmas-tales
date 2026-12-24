package it.crystalnest.christmas_tales.mixin;

import it.crystalnest.christmas_tales.karma.Karma;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects into {@link PlayerTrigger} to track the victory event sent once to each raid hero.
 */
@Mixin(PlayerTrigger.class)
public abstract class PlayerTriggerMixin {
  /**
   * Injects at the end of the method {@link PlayerTrigger#trigger(ServerPlayer)}.<br>
   * Awards the responsible player independently of advancement completion.
   *
   * @param player responsible player.
   * @param ci callback information.
   */
  @Inject(method = "trigger", at = @At("TAIL"))
  private void onTrigger(ServerPlayer player, CallbackInfo ci) {
    if ((Object) this == CriteriaTriggers.RAID_WIN) {
      Karma.award(player, KarmaAction.HERO_OF_THE_VILLAGE);
    }
  }
}
