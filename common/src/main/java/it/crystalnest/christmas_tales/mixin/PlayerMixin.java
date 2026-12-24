package it.crystalnest.christmas_tales.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.crystalnest.christmas_tales.karma.Care;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Injects into {@link Player} to check outcomes of feeding, healing and repairing.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
  /**
   * Wraps the method {@link Player#interactOn(Entity, InteractionHand, Vec3)}.<br>
   * Credits only an actual increase in health or juvenile growth.
   *
   * @param entity interaction target.
   * @param hand interacting hand.
   * @param location clicked position.
   * @param original vanilla interaction.
   * @return the original result.
   */
  @WrapMethod(method = "interactOn")
  private InteractionResult wrapInteractOn(Entity entity, InteractionHand hand, Vec3 location, Operation<InteractionResult> original) {
    Care.Snapshot snapshot = (Object) this instanceof ServerPlayer player ? Care.before(player, entity) : null;
    InteractionResult result = original.call(entity, hand, location);
    if (snapshot != null && result.consumesAction()) {
      snapshot.finish(false);
    }
    return result;
  }
}
