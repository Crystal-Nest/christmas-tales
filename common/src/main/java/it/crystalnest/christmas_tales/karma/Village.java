package it.crystalnest.christmas_tales.karma;

import it.crystalnest.christmas_tales.handler.GameplayReloadListener;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Karma attribution for raids, rescues and villager promotions.
 */
public final class Village {
  /**
   * Marker copied by vanilla during zombie conversion in either direction.
   */
  public static final String CURED = "christmas_tales_cured";

  /**
   * Tag for an allay already rescued by a player.
   */
  private static final String FREED = "christmas_tales_freed";

  private Village() {}

  /**
   * Credits the initiating player even if they disconnect while the cure is underway.
   *
   * @param level server dimension.
   * @param villager successful conversion result.
   * @param starter initiating player, possibly {@code null}.
   */
  public static void cure(ServerLevel level, Villager villager, @Nullable UUID starter) {
    if (villager.addTag(CURED) && starter != null) {
      ServerPlayer player = level.getServer().getPlayerList().getPlayer(starter);
      if (player == null || Karma.counts(player)) {
        Karma.award(level, starter, KarmaAction.CURE_ZOMBIE_VILLAGER);
      }
    }
  }

  /**
   * Records the first trade to cross this career threshold before the delayed promotion animation.
   *
   * @param villager merchant.
   * @param previousXp experience before the transaction.
   */
  public static void trade(Villager villager, int previousXp) {
    int rank = villager.getVillagerData().level();
    if (VillagerData.canLevelUp(rank) && villager.getTradingPlayer() instanceof ServerPlayer player) {
      int threshold = VillagerData.getMaxXpPerLevel(rank);
      if (previousXp < threshold && villager.getVillagerXp() >= threshold && villager.addTag("christmas_tales_rank_" + (rank + 1))) {
        Karma.award(player, KarmaAction.PROMOTE_VILLAGER);
      }
    }
  }

  /**
   * Tracks the instigator of an Overworld raid until the village is defended or abandoned.
   *
   * @param player player consuming the omen.
   * @param raid affected raid.
   */
  public static void startRaid(ServerPlayer player, Raid raid) {
    ServerLevel level = player.level();
    if (level.dimension() == Level.OVERWORLD && !raid.hasFirstWaveSpawned() && Karma.counts(player)) {
      level.getRaids().getId(raid).ifPresent(id -> ChristmasData.get(level.getServer()).trackRaid(player.getUUID(), id, true));
    }
  }

  /**
   * Applies one penalty for leaving the active raid's radius or its dimension.
   *
   * @param player connected participant.
   */
  public static void checkRaids(ServerPlayer player) {
    ServerLevel world = player.level().getServer().overworld();
    ChristmasData data = ChristmasData.get(world.getServer());
    for (int id : data.raids(player.getUUID())) {
      Raid raid = world.getRaids().get(id);
      if (raid == null || raid.isOver() || raid.isStopped()) {
        data.trackRaid(player.getUUID(), id, false);
      } else if (player.isAlive()) {
        double radius = GameplayReloadListener.get(world.getServer()).karma().raidRadius();
        if (player.level() != world || player.distanceToSqr(Vec3.atCenterOf(raid.getCenter())) > radius * radius) {
          Karma.award(player, KarmaAction.ABANDON_RAID);
          data.trackRaid(player.getUUID(), id, false);
        }
      }
    }
  }

  /**
   * Uses opening an enclosure in a generated outpost or mansion as the rescue trigger.
   *
   * @param player player who successfully broke a block.
   * @param pos broken position.
   * @param state removed state.
   */
  public static void release(ServerPlayer player, BlockPos pos, BlockState state) {
    if (Karma.counts(player) && (state.is(BlockTags.FENCES) || state.is(BlockTags.DOORS) || state.is(BlockTags.BARS) || state.is(BlockTags.FENCE_GATES))) {
      ServerLevel level = player.level();
      AABB box = new AABB(pos).inflate(GameplayReloadListener.get(level.getServer()).karma().rescueRadius());
      List<Allay> allays = level.getEntitiesOfClass(Allay.class, box, mob -> mob.isAlive() && !mob.entityTags().contains(FREED));
      if (!allays.isEmpty() && level.structureManager().getStructureWithPieceAt(pos, holder -> holder.is(BuiltinStructures.PILLAGER_OUTPOST) || holder.is(BuiltinStructures.WOODLAND_MANSION)).isValid()) {
        for (Allay allay : allays) {
          if (allay.addTag(FREED)) {
            Karma.award(player, KarmaAction.FREE_ALLAY);
          }
        }
      }
    }
  }
}
