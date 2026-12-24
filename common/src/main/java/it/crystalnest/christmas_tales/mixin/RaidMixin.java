package it.crystalnest.christmas_tales.mixin;

import it.crystalnest.christmas_tales.karma.Combat;
import it.crystalnest.christmas_tales.karma.Village;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Injects into {@link Raid} to detect the player who started a raid.
 */
@Mixin(Raid.class)
public abstract class RaidMixin {
  /**
   * Injects at the return of the method {@link Raid#absorbRaidOmen(ServerPlayer)}.<br>
   * Tracks an omen only if it contributed to this raid.
   *
   * @param player player consuming the omen.
   * @param cir return callback.
   */
  @Inject(method = "absorbRaidOmen", at = @At("RETURN"))
  private void onAbsorbRaidOmen(ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
    if (cir.getReturnValueZ()) {
      Village.startRaid(player, (Raid) (Object) this);
    }
  }

  /**
   * Injects before the call to {@link Raider#applyRaidBuffs(ServerLevel, int, boolean)} inside the method {@link Raid#joinRaid(ServerLevel, int, Raider, BlockPos, boolean)}.<br>
   * Marks newly spawned wave members so their deaths remain neutral even after the raid ends.
   *
   * @param level raid world.
   * @param groupNumber wave number.
   * @param raider new wave member.
   * @param pos spawn position.
   * @param exists whether the raider already existed.
   * @param ci callback information.
   */
  @Inject(method = "joinRaid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/raid/Raider;applyRaidBuffs(Lnet/minecraft/server/level/ServerLevel;IZ)V"))
  private void onJoinRaid(ServerLevel level, int groupNumber, Raider raider, BlockPos pos, boolean exists, CallbackInfo ci) {
    raider.addTag(Combat.RAID_SPAWN);
  }
}
