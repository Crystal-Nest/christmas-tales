package it.crystalnest.christmas_tales.block;

import com.mojang.serialization.MapCodec;
import it.crystalnest.christmas_tales.block.entity.TreeTopperBlockEntity;
import it.crystalnest.christmas_tales.network.handler.TreeHandler;
import it.crystalnest.christmas_tales.sound.SoundRegistry;
import it.crystalnest.christmas_tales.tree.TreeShape;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Christmas tree topper with light and sound feedback.
 */
public final class TreeTopperBlock extends BaseEntityBlock {

  /**
   * True while the trunk, leaves, supports and gift clearance are valid.
   */
  public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

  /**
   * Outline of the central decoration.
   */
  private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(2, 8, 2, 14, 14, 14), Block.box(4, 14, 4, 12, 18, 12));

  /**
   * @param properties block settings.
   */
  public TreeTopperBlock(Properties properties) {
    super(properties);
    registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
  }

  @Override
  protected @NonNull MapCodec<TreeTopperBlock> codec() {
    return simpleCodec(TreeTopperBlock::new);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(ACTIVE);
  }

  @Override
  protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
    return SHAPE;
  }

  @Override
  protected void onPlace(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull BlockState oldState, boolean movedByPiston) {
    super.onPlace(state, level, pos, oldState, movedByPiston);
    if (level instanceof ServerLevel world && !oldState.is(this)) {
      world.scheduleTick(pos, this, 1);
    }
  }

  @Override
  public void setPlacedBy(@NonNull Level level, @NonNull BlockPos pos, @NonNull BlockState state, @Nullable LivingEntity by, @NonNull ItemStack stack) {
    if (level instanceof ServerLevel world && level.getBlockEntity(pos) instanceof TreeTopperBlockEntity storage) {
      storage.restore(stack);
      ChristmasData.get(world.getServer()).trackTopper(world, storage.id(), pos);
      refresh(world, pos);
    }
  }

  /**
   * Locates the topper directly above a clicked, continuous column of upright logs.
   *
   * @param world client or server world.
   * @param pos clicked block.
   * @return the topper location, or {@code null} if this is not a Christmas tree trunk.
   */
  public static @Nullable BlockPos aboveTrunk(BlockGetter world, BlockPos pos) {
    BlockPos current = pos;
    for (int height = 0; height <= TreeShape.MAX_LEVEL + 3; height++) {
      BlockState state = world.getBlockState(current);
      if (height > 0 && state.is(BlockTags.LEAVES)) {
        BlockPos star = current.above();
        return world.getBlockState(star).is(BlockRegistry.TOPPER.get()) ? star : null;
      }
      if (!TreeShape.isTrunk(state)) {
        return null;
      }
      current = current.above();
    }
    return null;
  }

  /**
   * Revalidates before interactions and delivery, updating the appearance only on transitions.
   *
   * @param world server level.
   * @param pos topper position.
   * @return current tree status.
   */
  public static TreeShape refresh(ServerLevel world, BlockPos pos) {
    TreeShape shape = TreeShape.inspect(world, pos);
    if (shape.active() && world.getBlockEntity(pos) instanceof TreeTopperBlockEntity storage && ChristmasData.get(world.getServer()).members(storage.id()).size() > shape.slots().size()) {
      shape = new TreeShape(shape.level(), shape.slots(), shape.empty(), "overbooked");
    }
    BlockState state = world.getBlockState(pos);
    if (state.hasProperty(ACTIVE) && state.getValue(ACTIVE) != shape.active() && !"unloaded".equals(shape.problem())) {
      world.setBlockAndUpdate(pos, state.setValue(ACTIVE, shape.active()));
      world.playSound(null, pos, shape.active() ? SoundRegistry.TOPPER_ON : SoundRegistry.TOPPER_OFF, SoundSource.BLOCKS, 0.55F, 1);
      world.sendParticles(shape.active() ? ParticleTypes.END_ROD : ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 12, 0.3, 0.45, 0.3, 0.01);
    }
    return shape;
  }

  @Override
  protected void tick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
    if (level.getBlockEntity(pos) instanceof TreeTopperBlockEntity storage) {
      ChristmasData.get(level.getServer()).trackTopper(level, storage.id(), pos);
    }
    TreeShape shape = refresh(level, pos);
    if (shape.active()) {
      List<BlockPos> offsets = TreeShape.footprint(shape.level());
      BlockPos leaf = pos.below(shape.level() + 1).offset(offsets.get(random.nextInt(offsets.size())));
      level.sendParticles(ParticleTypes.END_ROD, leaf.getX() + 0.5, leaf.getY() - 0.05, leaf.getZ() + 0.5, 0, 0, -0.035, 0, 1);
    }
    level.scheduleTick(pos, this, 30 + random.nextInt(11));
  }

  @Override
  public TreeTopperBlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
    return new TreeTopperBlockEntity(pos, state);
  }

  @Override
  protected @NonNull List<ItemStack> getDrops(@NonNull BlockState state, LootParams.Builder params) {
    if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TreeTopperBlockEntity storage) {
      return List.of(storage.item());
    }
    return List.of();
  }

  @Override
  protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, Player player, @NonNull BlockHitResult hitResult) {
    if (!player.isSecondaryUseActive() && !player.isSpectator()) {
      if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof TreeTopperBlockEntity storage) {
        TreeHandler.open(serverPlayer, storage, pos);
      }
      return InteractionResult.SUCCESS;
    }
    return InteractionResult.PASS;
  }
}
