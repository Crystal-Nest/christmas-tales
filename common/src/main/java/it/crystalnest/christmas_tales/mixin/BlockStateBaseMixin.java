package it.crystalnest.christmas_tales.mixin;

import it.crystalnest.christmas_tales.block.TreeTopperBlock;
import it.crystalnest.christmas_tales.block.entity.TreeTopperBlockEntity;
import it.crystalnest.christmas_tales.network.handler.TreeHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Injects into {@link BlockBehaviour.BlockStateBase} to open a tree from its trunk.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {

  /**
   * Injects at the return of the method {@link BlockBehaviour.BlockStateBase#useWithoutItem(Level, Player, BlockHitResult)}.<br>
   * Opens a connected topper after an unhandled block interaction and before the held item is used.
   *
   * @param level current level.
   * @param player interacting player.
   * @param hitResult targeted block.
   * @param cir interaction result.
   */
  @Inject(method = "useWithoutItem", at = @At("RETURN"), cancellable = true)
  private void onUseWithoutItem(Level level, Player player, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
    if (cir.getReturnValue() == InteractionResult.PASS && !player.isSpectator() && !player.isSecondaryUseActive()) {
      BlockPos clicked = hitResult.getBlockPos();
      BlockPos topper = TreeTopperBlock.aboveTrunk(level, clicked);
      if (topper != null) {
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(topper) instanceof TreeTopperBlockEntity storage) {
          TreeHandler.open(serverPlayer, storage, clicked);
        }
        cir.setReturnValue(InteractionResult.SUCCESS);
      }
    }
  }
}
