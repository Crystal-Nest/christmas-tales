package it.crystalnest.christmas_tales.client.color;

import it.crystalnest.christmas_tales.block.entity.GiftBlockEntity;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

/**
 * Block tint source for gift wrapping.
 */
public final class GiftTint implements BlockTintSource {
  @Override
  public int color(@NonNull BlockState state) {
    return -1;
  }

  @Override
  public int colorInWorld(@NonNull BlockState state, BlockAndTintGetter level, @NonNull BlockPos pos) {
    return level.getBlockEntity(pos) instanceof GiftBlockEntity storage ? storage.tint() : -1;
  }
}
