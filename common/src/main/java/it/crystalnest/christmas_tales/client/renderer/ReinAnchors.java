package it.crystalnest.christmas_tales.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import it.crystalnest.christmas_tales.client.animation.ReindeerAnimations;
import it.crystalnest.christmas_tales.client.animation.SeatedPose;
import it.crystalnest.christmas_tales.client.model.ReindeerModel;
import it.crystalnest.christmas_tales.client.model.SantaClausModel;
import it.crystalnest.christmas_tales.entity.Reindeer;
import it.crystalnest.christmas_tales.entity.Sleigh;
import it.crystalnest.christmas_tales.entity.SleighSeat;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

/**
 * Animated hand and mouth attachment points in sleigh coordinates.
 */
final class ReinAnchors {

  /**
   * Independent driver rig used to sample animated hands.
   */
  private final ModelPart seated;

  /**
   * Shared animation timing for both hand positions.
   */
  private final SeatedPose driver;

  /**
   * Shared flight rig for the nine reindeer.
   */
  private final Cheeks reindeer;

  /**
   * @param context rendering context for the current model layers.
   */
  ReinAnchors(EntityRendererProvider.Context context) {
    seated = context.bakeLayer(SantaClausModel.LAYER_LOCATION).getChild("seated");
    driver = new SeatedPose(seated);
    reindeer = new Cheeks(context.bakeLayer(ReindeerModel.ADULT_LAYER).getChild("root"));
  }

  /**
   * Follows a forearm through the exported parent chain.
   *
   * @param seated seated model root.
   * @param arm arm group name.
   * @param cube rotated arm cube.
   * @param x hand X in cube pixels.
   * @param y hand Y in cube pixels.
   * @param z hand Z in cube pixels.
   * @return attachment point measured from the driver's feet.
   */
  private static Vec3 hand(ModelPart seated, String arm, String cube, float x, float y, float z) {
    PoseStack pose = new PoseStack();
    ModelPart part = seated;
    for (String name : List.of("santa", "body", "group", arm, cube)) {
      part = part.getChild(name);
      part.translateAndRotate(pose);
    }
    return point(pose, x, y, z);
  }

  /**
   * Applies the same model origin and coordinate orientation as the living entity renderer.
   *
   * @param pose animated part hierarchy.
   * @param x X offset in model pixels.
   * @param y Y offset in model pixels.
   * @param z Z offset in model pixels.
   * @return unrotated local offset in blocks.
   */
  private static Vec3 point(PoseStack pose, float x, float y, float z) {
    Vector3f value = pose.last().pose().transformPosition(new Vector3f(x / 16, y / 16, z / 16));
    return new Vec3(value.x, 1.501 - value.y, -value.z);
  }

  /**
   * Updates the driver's animation before evaluating the two hands.
   *
   * @param age rider age in ticks.
   * @param seed rider seed shared with the visible pose.
   */
  void sample(float age, long seed) {
    driver.apply(age, true, seed);
  }

  /**
   * Locates the driver's hand in the animated pose.
   *
   * @param side signed vehicle side.
   * @return attachment relative to the sleigh.
   */
  Vec3 driver(int side) {
    return SleighSeat.DRIVER.position(0).add(side < 0 ? hand(seated, "right_arm", "right_sleeve", 0, 12.5F, 0) : hand(seated, "left_arm", "left_sleeve", 3, 10.5F, 1));
  }

  /**
   * Uses the client's interpolated passenger positions and flight clocks.
   *
   * @param team sleigh carrying the actors.
   * @param slot passenger seat.
   * @param side signed vehicle side.
   * @param partialTick interpolation factor.
   * @return corresponding cheek anchor in unrotated vehicle coordinates.
   */
  Vec3 mouth(Sleigh team, SleighSeat slot, int side, float partialTick) {
    if (team.getPassengers().get(slot.ordinal()) instanceof Reindeer deer) {
      Vec3 seat = deer.getPosition(partialTick).subtract(team.getPosition(partialTick)).yRot((float) Math.toRadians(team.getYRot(partialTick)));
      return seat.add(reindeer.anchor(team.flightMillis(deer, partialTick), side));
    }
    return slot.position(0);
  }

  /**
   * Mouth anchors cached for the current flight pose.
   */
  private static final class Cheeks {

    /**
     * Independent parts prevent sampling from changing the visible model.
     */
    private final List<ModelPart> parts;

    /**
     * Four transforms from the root bone through the neck to the head.
     */
    private final List<ModelPart> chain;

    /**
     * Root of the independent flight rig.
     */
    private final ModelPart root;

    /**
     * Most recently sampled point in the clip.
     */
    private long sample = Long.MIN_VALUE;

    /**
     * Anchor on the negative X face.
     */
    private Vec3 right;

    /**
     * Anchor on the positive X face.
     */
    private Vec3 left;

    /**
     * @param rig independent flight rig.
     */
    private Cheeks(ModelPart rig) {
      parts = rig.getAllParts();
      ModelPart body = rig.getChild("body");
      ModelPart neck = body.getChild("neck");
      chain = List.of(rig, body, neck, neck.getChild("head"));
      root = rig;
    }

    /**
     * Samples the animated head on the same timeline as its rendered model.
     *
     * @param age milliseconds since this passenger started flying.
     * @param side signed vehicle side.
     * @return offset measured from the passenger's feet.
     */
    private Vec3 anchor(long age, int side) {
      if (age != sample) {
        parts.forEach(ModelPart::resetPose);
        ReindeerAnimations.fly(root, age);
        PoseStack pose = new PoseStack();
        for (ModelPart part : chain) {
          part.translateAndRotate(pose);
        }
        // The local head axes point down (+Y) and towards the muzzle (-Z).
        right = point(pose, -3.55F, -0.4F, -7.5F);
        left = point(pose, 3.55F, -0.4F, -7.5F);
        sample = age;
      }
      return side < 0 ? right : left;
    }
  }
}
