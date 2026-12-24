package it.crystalnest.christmas_tales.client.animation;

import it.crystalnest.christmas_tales.client.renderer.ReindeerRenderState;
import it.crystalnest.christmas_tales.entity.SleighSeat;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Procedural reindeer poses for ground movement and flight.
 */
public final class ReindeerAnimations {

  private ReindeerAnimations() {}

  /**
   * Applies appearance and motion after the renderer resets the pose.
   *
   * @param root exported root bone.
   * @param state interpolated living entity state.
   */
  public static void pose(ModelPart root, ReindeerRenderState state) {
    ModelPart body = root.getChild("body");
    ModelPart neck = body.getChild("neck");
    ModelPart head = neck.getChild("head");
    if (!state.isBaby) {
      neck.getChild("collar").visible = state.harnessed;
      head.getChild("rudolph_nose").visible = state.rudolph;
    }
    if (!state.isBaby && state.flightMillis >= 0) {
      fly(root, state.flightMillis);
    } else {
      float pitch = state.xRot * Mth.DEG_TO_RAD;
      neck.yRot += Math.clamp(state.yRot, -20F, 20F) * Mth.DEG_TO_RAD;
      neck.xRot += pitch;
      float speed = state.walkAnimationSpeed;
      float amplitude = state.running ? 1F : 1.18F;
      float stride = Mth.cos((state.isInWater ? 0.2F : 1F) * state.walkAnimationPos * 0.6662F + Mth.PI) * speed * amplitude;
      root.getChild("front_left_leg").xRot = stride * 0.8F;
      root.getChild("front_right_leg").xRot = -stride * 0.8F;
      root.getChild("back_left_leg").xRot = -stride * 0.5F;
      root.getChild("back_right_leg").xRot = stride * 0.5F;
      neck.xRot += Mth.cos(state.walkAnimationPos * 0.8F) * 0.15F * speed;
      body.getChild("tail").yRot += stride * 0.18F / amplitude;
    }
  }

  /**
   * Samples the two-second airborne cycle for both the mesh and the rein attachments.
   *
   * @param root neutral exported root bone.
   * @param millis flight time with the individual passenger offset.
   */
  public static void fly(ModelPart root, long millis) {
    int period = SleighSeat.PERIOD * 50;
    float phase = Math.floorMod(millis, period) * Mth.TWO_PI / period;
    float lift = Mth.sin(phase);
    float sweep = Mth.cos(phase - 1.96F);
    float relax = (1 - Mth.cos(phase)) * 0.5F;
    root.y -= 3 * lift;
    ModelPart body = root.getChild("body");
    ModelPart neck = body.getChild("neck");
    ModelPart head = neck.getChild("head");
    neck.xRot += 27.5F * Mth.DEG_TO_RAD;
    head.xRot += (-40 + 10 * relax) * Mth.DEG_TO_RAD;
    head.getChild("left_ear").yRot = relax * 37.5F * Mth.DEG_TO_RAD;
    head.getChild("right_ear").yRot = -relax * 42.5F * Mth.DEG_TO_RAD;
    body.getChild("tail").xRot = (-22.5F - 32.5F * relax) * Mth.DEG_TO_RAD;
    float front = (-15 + 27.5F * sweep) * Mth.DEG_TO_RAD;
    float back = (26 - 39 * sweep) * Mth.DEG_TO_RAD;
    root.getChild("front_left_leg").xRot = front;
    root.getChild("front_right_leg").xRot = front;
    root.getChild("back_left_leg").xRot = back;
    root.getChild("back_right_leg").xRot = back;
  }
}
