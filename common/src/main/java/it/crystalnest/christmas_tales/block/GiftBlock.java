package it.crystalnest.christmas_tales.block;

import com.mojang.serialization.MapCodec;
import it.crystalnest.christmas_tales.block.entity.GiftBlockEntity;
import it.crystalnest.christmas_tales.gift.Gifts;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Block for placed wrapped and signed gifts.
 */
public final class GiftBlock extends BaseEntityBlock {
  /**
   * Property indicating the presence of a signed card.
   */
  public static final BooleanProperty SIGNED = BooleanProperty.create("signed");

  /**
   * Gift outline and collision shape.
   */
  private static final VoxelShape SHAPE = Block.box(1.75, 0, 1.75, 14.25, 13, 14.25);

  /**
   * @param properties block settings.
   */
  public GiftBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any().setValue(SIGNED, false));
  }

  @Override
  protected @NonNull MapCodec<GiftBlock> codec() {
    return simpleCodec(GiftBlock::new);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(SIGNED);
  }

  @Override
  protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
    return SHAPE;
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return appearance(context.getItemInHand());
  }

  /**
   * Returns the block state for the given gift.
   *
   * @param item original item.
   * @return visible wrapping.
   */
  private BlockState appearance(ItemStack item) {
    return defaultBlockState().setValue(SIGNED, item.is(ItemRegistry.SIGNED_GIFT.get()));
  }

  /**
   * Places a gift if the target position is empty.
   *
   * @param level destination world.
   * @param pos selected slot.
   * @param item signed gift.
   * @return whether the entire placement succeeded.
   */
  public static boolean deliver(ServerLevel level, BlockPos pos, ItemStack item) {
    if (level.isEmptyBlock(pos) && level.setBlockAndUpdate(pos, BlockRegistry.GIFT.get().appearance(item))) {
      if (level.getBlockEntity(pos) instanceof GiftBlockEntity storage) {
        storage.store(item);
        return true;
      }
      level.removeBlock(pos, false);
    }
    return false;
  }

  @Override
  public GiftBlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
    return new GiftBlockEntity(pos, state);
  }

  @Override
  public void setPlacedBy(Level level, @NonNull BlockPos pos, @NonNull BlockState state, @Nullable LivingEntity by, @NonNull ItemStack stack) {
    if (level.getBlockEntity(pos) instanceof GiftBlockEntity storage) {
      storage.store(stack);
    }
  }

  @Override
  protected @NonNull List<ItemStack> getDrops(@NonNull BlockState state, LootParams.Builder params) {
    if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof GiftBlockEntity storage) {
      ItemStack stack = storage.item();
      if (!stack.isEmpty()) {
        return List.of(stack);
      }
    }
    return List.of();
  }

  @Override
  protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull BlockHitResult hitResult) {
    if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof GiftBlockEntity storage && !player.isSpectator()) {
      if (!player.isShiftKeyDown()) {
        ItemStack item = storage.item();
        if (level.removeBlock(pos, false)) {
          Gifts.open(serverPlayer, item);
        }
      }
    }
    return player.isShiftKeyDown() ? InteractionResult.PASS : InteractionResult.SUCCESS;
  }
}
