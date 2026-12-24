package it.crystalnest.christmas_tales.world;

import it.crystalnest.christmas_tales.entity.EntityTypeRegistry;
import it.crystalnest.christmas_tales.entity.Krampus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Spawn search for a Krampus encounter, including bedside ambushes.
 */
public final class KrampusEncounter {
  /**
   * Vertical offsets to search in order, preferring the player's floor.
   */
  private static final int[] HEIGHTS = {0, 1, -1, 2, -2, 3, -3};

  private KrampusEncounter() {}

  /**
   * Searches loaded positions around the player, approaching closer on sleep attempts.
   *
   * @param player intended target.
   * @param karma score at the roll.
   * @return the new actor or {@code null} when no safe position was found.
   */
  public static @Nullable Krampus manifest(ServerPlayer player, double karma) {
    ServerLevel level = player.level();
    Krampus mob = EntityTypeRegistry.KRAMPUS.get().create(level, EntitySpawnReason.EVENT);
    if (mob != null && player.isAlive() && !player.isSpectator() && !player.isCreative()) {
      if (player.isSleeping() && positionByBed(mob, level, player)) {
        return mob.appear(player, karma);
      }
      double start = level.getRandom().nextDouble() * Math.PI * 2;
      for (int radius = player.isSleeping() ? 3 : 7; radius <= 15; radius += 2) {
        for (int i = 0; i < 12; i++) {
          double angle = start + i * Math.PI / 6;
          int x = (int) Math.round(Math.cos(angle) * radius);
          int z = (int) Math.round(Math.sin(angle) * radius);
          for (int height : HEIGHTS) {
            BlockPos pos = player.blockPosition().offset(x, height, z);
            if (safePosition(mob, level, player, pos)) {
              return mob.appear(player, karma);
            }
          }
        }
      }
    }
    return null;
  }

  /**
   * Tries the preferred spot beyond the foot of the bed before the adjacent alternatives.
   *
   * @param mob unspawned manifestation.
   * @param level target world.
   * @param player sleeping target.
   * @return whether the mob was positioned at the bedside.
   */
  private static boolean positionByBed(Krampus mob, ServerLevel level, ServerPlayer player) {
    if (player.getSleepingPos().isPresent()) {
      BlockPos bed = player.getSleepingPos().get();
      BlockState state = level.getBlockState(bed);
      if (state.getBlock() instanceof BedBlock) {
        Direction outward = state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        BlockPos foot = state.getValue(BedBlock.PART) == BedPart.HEAD ? bed.relative(outward) : bed;
        BlockPos preferred = foot.relative(outward, 2);
        for (BlockPos candidate : new BlockPos[]{preferred, preferred.relative(outward.getClockWise()), preferred.relative(outward.getCounterClockWise()), foot.relative(outward)}) {
          if ((!candidate.equals(preferred) || level.getBlockState(foot.relative(outward)).isAir()) && safePosition(mob, level, player, candidate)) {
            return true;
          }
        }
      }
    }
    return false;
  }

  /**
   * Tests ground, body space and hazards. A closed door or solid wall cannot isolate the first spawn.
   *
   * @param mob unspawned manifestation.
   * @param level target world.
   * @param player intended target.
   * @param pos candidate feet position.
   * @return whether the entity has been positioned safely.
   */
  private static boolean safePosition(Krampus mob, ServerLevel level, ServerPlayer player, BlockPos pos) {
    if (level.isInWorldBounds(pos.above(2)) && level.isInWorldBounds(pos.below()) && level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos)) {
      BlockPos floor = pos.below();
      BlockState state = level.getBlockState(floor);
      if (state.isFaceSturdy(level, floor, Direction.UP) && !state.is(Blocks.MAGMA_BLOCK) && !state.is(Blocks.CACTUS) && !state.is(BlockTags.CAMPFIRES)) {
        for (int dy = 0; dy < 3; dy++) {
          BlockState body = level.getBlockState(pos.above(dy));
          if (body.is(BlockTags.FIRE) || body.is(Blocks.POWDER_SNOW) || body.is(Blocks.SWEET_BERRY_BUSH) || !body.getFluidState().isEmpty()) {
            return false;
          }
        }
        Vec3 center = Vec3.atBottomCenterOf(pos);
        Vec3 delta = player.position().subtract(center);
        float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
        mob.snapTo(center, yaw, 0);
        mob.setYHeadRot(yaw);
        mob.setYBodyRot(yaw);
        double distance = mob.distanceToSqr(player);
        if ((player.isSleeping() || distance >= 5) && level.noCollision(mob, mob.getBoundingBox()) && level.getEntities(mob, mob.getBoundingBox(), Entity::isAlive).isEmpty() && mob.hasLineOfSight(player)) {
          if (distance <= 6.25) {
            return true;
          }
          // A new mob has not ticked yet. Ground navigation requires the verified floor contact.
          mob.setOnGround(true);
          Path path = mob.getNavigation().createPath(player, 1);
          return path != null && path.canReach();
        }
      }
    }
    return false;
  }
}
