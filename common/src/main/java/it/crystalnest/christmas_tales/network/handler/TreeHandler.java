package it.crystalnest.christmas_tales.network.handler;

import it.crystalnest.christmas_tales.block.TreeTopperBlock;
import it.crystalnest.christmas_tales.block.entity.TreeTopperBlockEntity;
import it.crystalnest.christmas_tales.network.packet.TreeActionPacket;
import it.crystalnest.christmas_tales.network.packet.TreePacket;
import it.crystalnest.christmas_tales.tree.TreeShape;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Server handler for Christmas tree subscriptions.
 */
public final class TreeHandler {

  /**
   * Latest offered change for each connected player.
   */
  private static final Map<ServerPlayer, Session> sessions = new WeakHashMap<>();

  private TreeHandler() {}

  /**
   * Opens a snapshot bound to the clicked block and current subscription.
   *
   * @param player interacting player.
   * @param topper connected topper.
   * @param clicked trunk segment or topper within reach.
   */
  public static void open(ServerPlayer player, TreeTopperBlockEntity topper, BlockPos clicked) {
    ServerLevel level = player.level();
    ChristmasData data = ChristmasData.get(level.getServer());
    TreeShape shape = TreeTopperBlock.refresh(level, topper.getBlockPos());
    UUID previous = data.subscription(player.getUUID());
    UUID token = UUID.randomUUID();
    List<String> names = data.members(topper.id()).stream().map(data::name).sorted(String.CASE_INSENSITIVE_ORDER).toList();
    String action = "";
    sessions.remove(player);
    if (topper.id().equals(previous)) {
      action = "leave";
    } else if (shape.active() && names.size() < shape.slots().size()) {
      action = previous == null ? "join" : "switch";
    }
    if (!action.isEmpty()) {
      sessions.put(player, new Session(token, level.dimension(), clicked.immutable(), topper.getBlockPos(), topper.id(), previous));
    }
    String status = shape.active() ? "active" : shape.problem();
    player.connection.send(new ClientboundCustomPayloadPacket(new TreePacket(token, shape.level(), shape.slots().size(), shape.empty().size(), status, action, names)));
  }

  /**
   * Consumes the matching request and reports the result to the player.
   *
   * @param player authenticated player.
   * @param packet requested interaction.
   */
  public static void handle(ServerPlayer player, TreeActionPacket packet) {
    Session session = sessions.get(player);
    if (session != null && session.token().equals(packet.session())) {
      sessions.remove(player);
      player.sendSystemMessage(Component.translatable("tree.christmas_tales." + apply(player, session)));
    }
  }

  /**
   * Rechecks reach, identity and capacity before changing either subscription.
   *
   * @param player authenticated player.
   * @param session original interaction.
   * @return localization suffix for the outcome.
   */
  private static String apply(ServerPlayer player, Session session) {
    ServerLevel level = player.level();
    BlockPos pos = session.pos();
    if (player.isAlive() && !player.isSpectator() && level.dimension() == session.dimension() && player.isWithinBlockInteractionRange(session.clicked(), 1) && level.hasChunkAt(pos)) {
      ChristmasData data = ChristmasData.get(level.getServer());
      UUID id = player.getUUID();
      boolean connected = pos.equals(session.clicked()) || pos.equals(TreeTopperBlock.aboveTrunk(level, session.clicked()));
      if (connected && level.getBlockEntity(pos) instanceof TreeTopperBlockEntity topper && session.tree().equals(topper.id()) && Objects.equals(session.previous(), data.subscription(id))) {
        if (session.tree().equals(session.previous())) {
          data.leave(id, session.tree());
          TreeTopperBlock.refresh(level, pos);
          return "left";
        }
        TreeShape shape = TreeTopperBlock.refresh(level, pos);
        if (shape.active() && data.join(id, session.tree(), shape.slots().size())) {
          return "joined";
        }
      }
    }
    return "changed";
  }

  /**
   * Server-side context of a subscription change.
   *
   * @param token interaction identifier.
   * @param dimension level of the interaction.
   * @param clicked block used to open the screen.
   * @param pos topper position.
   * @param tree topper identity.
   * @param previous previous subscription or {@code null} if absent.
   */
  private record Session(UUID token, ResourceKey<Level> dimension, BlockPos clicked, BlockPos pos, UUID tree, @Nullable UUID previous) {}
}
