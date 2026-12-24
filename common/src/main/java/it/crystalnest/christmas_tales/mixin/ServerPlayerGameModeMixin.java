package it.crystalnest.christmas_tales.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.crystalnest.christmas_tales.karma.Village;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Injects into {@link ServerPlayerGameMode} to track allay rescues after successful block breaks.
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
  /**
   * Shadowed {@link ServerPlayerGameMode#player}.<br>
   * Server player breaking the enclosure.
   */
  @Shadow
  @Final
  protected ServerPlayer player;

  /**
   * Wraps the method {@link ServerPlayerGameMode#destroyBlock(BlockPos)}.<br>
   * Checks for a cage only after a successful block break.
   *
   * @param pos targeted position.
   * @param original vanilla block break.
   * @return the original result.
   */
  @WrapMethod(method = "destroyBlock")
  private boolean wrapDestroyBlock(BlockPos pos, Operation<Boolean> original) {
    BlockState state = player.level().getBlockState(pos);
    boolean removed = original.call(pos);
    if (removed && !player.level().getBlockState(pos).is(state.getBlock())) {
      Village.release(player, pos, state);
    }
    return removed;
  }
}
