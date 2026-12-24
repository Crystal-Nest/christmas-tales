package it.crystalnest.christmas_tales.tree;

import it.crystalnest.christmas_tales.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot of a Christmas tree and its available gift spaces.
 *
 * @param level number of complete layers.
 * @param slots all gift positions at the base.
 * @param empty available positions.
 * @param problem short diagnostic key, empty for an active tree.
 */
public record TreeShape(int level, List<BlockPos> slots, List<BlockPos> empty, String problem) {
  /**
   * Vanilla tag for logs that can form a Christmas tree trunk.
   */
  private static final TagKey<Block> LOGS_THAT_BURN = TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("logs_that_burn"));

  /**
   * Largest supported canopy radius.
   */
  public static final int MAX_LEVEL = 4;

  /**
   * Precomputed offsets including every ring up to the requested radius.
   */
  private static final List<List<BlockPos>> DISKS = List.of(List.of(), disk(1), disk(2), disk(3), disk(4));

  /**
   * Creates the footprint with a quarter-block allowance around its radius.
   *
   * @param radius canopy radius.
   * @return all positions except the trunk.
   */
  private static List<BlockPos> disk(int radius) {
    List<BlockPos> positions = new ArrayList<>();
    for (int x = -radius; x <= radius; x++) {
      for (int z = -radius; z <= radius; z++) {
        int distance = x * x + z * z;
        if (distance > 0 && distance * 16 <= (4 * radius + 1) * (4 * radius + 1)) {
          positions.add(new BlockPos(x, 0, z));
        }
      }
    }
    return List.copyOf(positions);
  }

  /**
   * Returns the horizontal offsets of a complete canopy layer.
   *
   * @param radius requested layer from one to four.
   * @return immutable offsets.
   */
  public static List<BlockPos> footprint(int radius) {
    return DISKS.get(radius);
  }

  /**
   * Checks the orientation and material of a trunk segment.
   *
   * @param state candidate segment.
   * @return whether the block is upright Overworld wood.
   */
  public static boolean isTrunk(BlockState state) {
    return state.is(LOGS_THAT_BURN) && state.getValueOrElse(BlockStateProperties.AXIS, Direction.Axis.X) == Direction.Axis.Y;
  }

  /**
   * Tests availability without creating a chunk ticket.
   *
   * @param world level to check.
   * @param star tree topper position.
   * @return whether the full envelope can be inspected.
   */
  public static boolean loaded(LevelReader world, BlockPos star) {
    return world.hasChunksAt(star.offset(-MAX_LEVEL, -9, -MAX_LEVEL), star.offset(MAX_LEVEL, 0, MAX_LEVEL));
  }

  /**
   * Counts complete layers of leaves below the top leaf.
   *
   * @param world blocks around the topper.
   * @param star tree topper position.
   * @return number of consecutive complete layers.
   */
  private static int canopyHeight(BlockGetter world, BlockPos star) {
    int height = 0;
    boolean complete = world.getBlockState(star.below()).is(BlockTags.LEAVES);
    while (height < MAX_LEVEL && complete) {
      BlockPos center = star.below(height + 2);
      for (BlockPos offset : footprint(height + 1)) {
        if (!world.getBlockState(center.offset(offset)).is(BlockTags.LEAVES)) {
          complete = false;
          break;
        }
      }
      if (complete) {
        height++;
      }
    }
    return height;
  }

  /**
   * Selects the canopy first. A blocked gift position cannot downgrade a larger tree.
   *
   * @param world server level.
   * @param star tree topper position.
   * @return the valid structure or the first failed condition.
   */
  public static TreeShape inspect(ServerLevel world, BlockPos star) {
    if (world.dimension() != Level.OVERWORLD) {
      return new TreeShape(0, List.of(), List.of(), "dimension");
    }
    if (loaded(world, star)) {
      int height = canopyHeight(world, star);
      if (height > 0) {
        BlockPos base = star.below(height + 4);
        List<BlockPos> positions = footprint(height).stream().map(base::offset).toList();
        for (int i = 2; i <= height + 4; i++) {
          BlockState log = world.getBlockState(star.below(i));
          if (!isTrunk(log)) {
            return new TreeShape(height, positions, List.of(), "trunk");
          }
        }
        List<BlockPos> available = new ArrayList<>();
        for (BlockPos slot : positions) {
          BlockState bottom = world.getBlockState(slot.below());
          if (!bottom.isFaceSturdy(world, slot.below(), Direction.UP)) {
            return new TreeShape(height, positions, List.of(), "floor");
          }
          if (!world.isEmptyBlock(slot.above()) || !world.isEmptyBlock(slot.above(2))) {
            return new TreeShape(height, positions, List.of(), "clearance");
          }
          if (world.isEmptyBlock(slot)) {
            available.add(slot);
          } else if (!world.getBlockState(slot).is(BlockRegistry.GIFT.get())) {
            return new TreeShape(height, positions, List.of(), "obstacle");
          }
        }
        return new TreeShape(height, positions, List.copyOf(available), "");
      }
      return new TreeShape(0, List.of(), List.of(), "leaves");
    }
    return new TreeShape(0, List.of(), List.of(), "unloaded");
  }

  /**
   * Returns whether a delivery may use this structure.
   *
   * @return true for a complete tree, even when every position is occupied.
   */
  public boolean active() {
    return problem.isEmpty();
  }
}
