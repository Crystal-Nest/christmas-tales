package it.crystalnest.christmas_tales.network.packet;

import io.netty.buffer.ByteBuf;
import it.crystalnest.christmas_tales.Constants;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.UUID;

/**
 * Christmas tree snapshot for one interaction.
 *
 * @param session single-use interaction identifier.
 * @param level canopy level.
 * @param capacity gift spaces.
 * @param free empty spaces.
 * @param status localization suffix for the validation result.
 * @param action available action or an empty string.
 * @param names registered player names.
 */
public record TreePacket(UUID session, int level, int capacity, int free, String status, String action, List<String> names) implements CustomPacketPayload {
  /**
   * Packet identifier.
   */
  public static final Type<TreePacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "tree"));

  /**
   * Packet stream codec.
   */
  public static final StreamCodec<ByteBuf, TreePacket> CODEC = StreamCodec.composite(
    UUIDUtil.STREAM_CODEC,
    TreePacket::session,
    ByteBufCodecs.VAR_INT,
    TreePacket::level,
    ByteBufCodecs.VAR_INT,
    TreePacket::capacity,
    ByteBufCodecs.VAR_INT,
    TreePacket::free,
    ByteBufCodecs.stringUtf8(32),
    TreePacket::status,
    ByteBufCodecs.stringUtf8(16),
    TreePacket::action,
    ByteBufCodecs.stringUtf8(64).apply(ByteBufCodecs.list(60)),
    TreePacket::names,
    TreePacket::new
  );

  @Override
  public @NonNull Type<TreePacket> type() {
    return TYPE;
  }
}
