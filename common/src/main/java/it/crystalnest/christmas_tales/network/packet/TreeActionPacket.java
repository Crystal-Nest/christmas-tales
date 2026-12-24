package it.crystalnest.christmas_tales.network.packet;

import io.netty.buffer.ByteBuf;
import it.crystalnest.christmas_tales.Constants;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

/**
 * Request to perform the subscription change offered by the server.
 *
 * @param session single-use interaction identifier.
 */
public record TreeActionPacket(UUID session) implements CustomPacketPayload {
  /**
   * Packet identifier.
   */
  public static final Type<TreeActionPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "tree_action"));

  /**
   * Packet stream codec.
   */
  public static final StreamCodec<ByteBuf, TreeActionPacket> CODEC = StreamCodec.composite(UUIDUtil.STREAM_CODEC, TreeActionPacket::session, TreeActionPacket::new);

  @Override
  public @NonNull Type<TreeActionPacket> type() {
    return TYPE;
  }
}
