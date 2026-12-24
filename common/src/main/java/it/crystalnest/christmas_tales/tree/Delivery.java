package it.crystalnest.christmas_tales.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.crystalnest.christmas_tales.block.GiftBlock;
import it.crystalnest.christmas_tales.block.TreeTopperBlock;
import it.crystalnest.christmas_tales.block.entity.GiftBlockEntity;
import it.crystalnest.christmas_tales.block.entity.TreeTopperBlockEntity;
import it.crystalnest.christmas_tales.gift.GiftGenerator;
import it.crystalnest.christmas_tales.gift.Gifts;
import it.crystalnest.christmas_tales.item.component.GiftSeal;
import it.crystalnest.christmas_tales.particle.ParticleRegistry;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Allocation and placement of signed presents for a single visit.
 */
public final class Delivery {

  /**
   * Fewest existing presents first, then highest karma and finally a random tiebreaker.
   */
  private static final Comparator<Candidate> PRIORITY = Comparator.comparingInt(Candidate::existing).thenComparing(Comparator.comparingDouble(Candidate::score).reversed()).thenComparingLong(Candidate::seed);

  private Delivery() {}

  /**
   * Attempts one batch without loading chunks or replacing existing gifts.
   *
   * @param world destination level.
   * @param pos expected topper position.
   * @param tree expected topper identity.
   * @param orders eligible players with their visit snapshots.
   * @return number of gifts placed, or {@code -1} if the area is unloaded and the batch can be retried.
   */
  public static int send(ServerLevel world, BlockPos pos, UUID tree, Map<UUID, Order> orders) {
    if (TreeShape.loaded(world, pos)) {
      if (world.getBlockEntity(pos) instanceof TreeTopperBlockEntity storage && storage.id().equals(tree)) {
        TreeShape shape = TreeTopperBlock.refresh(world, pos);
        if (shape.active() && !shape.empty().isEmpty()) {
          return place(world, shape, tree, orders);
        }
      }
      return 0;
    }
    return -1;
  }

  /**
   * Assigns empty spaces in priority order and plays one chime for the batch.
   *
   * @param world destination level.
   * @param shape validated tree.
   * @param tree topper identity.
   * @param orders eligible players.
   * @return number of placed gifts.
   */
  private static int place(ServerLevel world, TreeShape shape, UUID tree, Map<UUID, Order> orders) {
    ChristmasData data = ChristmasData.get(world.getServer());
    Map<UUID, Integer> existing = new HashMap<>();
    for (BlockPos slot : shape.slots()) {
      if (world.getBlockEntity(slot) instanceof GiftBlockEntity storage) {
        GiftSeal seal = storage.seal();
        if (seal != null) {
          seal.card().ifPresent(card -> existing.merge(card.recipient(), 1, Integer::sum));
        }
      }
    }
    List<Candidate> sorted = new ArrayList<>();
    for (UUID id : data.members(tree)) {
      Order order = orders.get(id);
      if (order != null) {
        sorted.add(new Candidate(id, existing.getOrDefault(id, 0), order.score(), order.seed()));
      }
    }
    sorted.sort(PRIORITY);
    List<BlockPos> available = new ArrayList<>(shape.empty());
    int placed = 0;
    for (Candidate candidate : sorted) {
      if (!available.isEmpty()) {
        RandomSource random = RandomSource.create(candidate.seed());
        String name = data.name(candidate.id());
        List<ItemStack> contents = GiftGenerator.roll(world, candidate.score(), random);
        if (!contents.isEmpty()) {
          ItemStack wrapped = Gifts.wrap(contents, List.of(DyeColor.byId(random.nextInt(16))));
          GiftSeal identity = new GiftSeal(UUID.randomUUID(), Optional.empty(), false, Optional.empty());
          GiftSeal.Card card = new GiftSeal.Card("", candidate.id(), name, "");
          ItemStack gift = Gifts.sign(wrapped, identity, card);
          BlockPos target = available.remove(random.nextInt(available.size()));
          if (GiftBlock.deliver(world, target, gift)) {
            world.sendParticles(ParticleRegistry.GIFT_SPARKLE.get(), target.getX() + 0.5, target.getY() + 0.6, target.getZ() + 0.5, 14, 0.32, 0.3, 0.32, 0.025);
            if (placed == 0) {
              world.playSound(null, target, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1, 1);
            }
            placed++;
          }
        }
      }
    }
    return placed;
  }

  /**
   * Visit snapshot for one eligible player.
   *
   * @param score karma before decay.
   * @param seed independent draw for priority, contents and placement.
   */
  public record Order(double score, long seed) {
    /**
     * Persistent snapshot for an unloaded tree.
     */
    public static final Codec<Order> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
        Codec.DOUBLE.fieldOf("score").forGetter(Order::score),
        Codec.LONG.fieldOf("seed").forGetter(Order::seed)
      ).apply(instance, Order::new)
    );
  }

  /**
   * One eligible player for the current batch.
   *
   * @param id recipient UUID.
   * @param existing unopened gifts already on this footprint.
   * @param score visit snapshot.
   * @param seed persistent random source.
   */
  private record Candidate(UUID id, int existing, double score, long seed) {}
}
