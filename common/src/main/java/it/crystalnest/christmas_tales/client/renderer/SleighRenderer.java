package it.crystalnest.christmas_tales.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.client.model.SleighModel;
import it.crystalnest.christmas_tales.entity.Sleigh;
import it.crystalnest.christmas_tales.entity.SleighSeat;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

/**
 * Sleigh renderer with four reins attached to the animated passengers.
 */
public final class SleighRenderer extends EntityRenderer<Sleigh, SleighRenderer.State> {

  /**
   * Sleigh body material.
   */
  private static final RenderType MATERIAL = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/sleigh.png"));

  /**
   * Body and runners with the pivot at ground level.
   */
  private final ModelPart body;

  /**
   * Pose-aware attachment points for the four reins.
   */
  private final ReinAnchors anchors;

  /**
   * @param context rendering context.
   */
  public SleighRenderer(EntityRendererProvider.Context context) {
    super(context);
    anchors = new ReinAnchors(context);
    body = context.bakeLayer(SleighModel.LAYER_LOCATION).getChild("sleigh");
  }

  @Override
  public @NonNull State createRenderState() {
    return new State();
  }

  @Override
  protected @NonNull AABB getBoundingBoxForCulling(@NonNull Sleigh entity) {
    return entity.getBoundingBox().inflate(17, 3, 17);
  }

  @Override
  public void extractRenderState(@NonNull Sleigh entity, @NonNull State state, float partialTick) {
    super.extractRenderState(entity, state, partialTick);
    state.yaw = entity.getYRot(partialTick);
    state.lightCoords = LightCoordsUtil.lightCoordsWithEmission(state.lightCoords, 11);
    if (entity.hasTeam()) {
      state.leashStates = new ArrayList<>(58);
      Vec3 center = entity.getPosition(partialTick);
      Entity rider = entity.getPassengers().getFirst();
      anchors.sample(rider.tickCount + partialTick, rider.getUUID().getLeastSignificantBits());
      for (int side : new int[]{-1, 1}) {
        Vec3 hands = anchors.driver(side);
        Vec3 hook = new Vec3(side * 0.70, 0.74, 1.21);
        attach(state, center, hands, hook);
        Vec3 leader = anchors.mouth(entity, SleighSeat.LEADER, side, partialTick);
        for (int cheek : new int[]{-1, 1}) {
          Vec3 from = hook;
          for (SleighSeat seat : SleighSeat.ORDER) {
            if (seat.side() == side) {
              Vec3 to = anchors.mouth(entity, seat, cheek, partialTick);
              // Keep each rein outside the flank until it passes the shoulder.
              Vec3 flank = to.add(cheek * 0.34, -0.16, -1.72);
              Vec3 shoulder = to.add(cheek * 0.34, -0.08, -0.48);
              attach(state, center, from, flank);
              attach(state, center, flank, shoulder);
              attach(state, center, shoulder, to);
              from = to;
            }
          }
          Vec3 guide = leader.add(side * (cheek == side ? 0.56 : 0.32), -0.09, -0.68);
          attach(state, center, from, guide);
          attach(state, center, guide, leader);
        }
      }
    }
  }

  /**
   * Builds a taut segment with the same interpolated yaw as the vehicle.
   *
   * @param state current frame.
   * @param center interpolated origin.
   * @param from local start.
   * @param to local end.
   */
  private static void attach(State state, Vec3 center, Vec3 from, Vec3 to) {
    float turn = (float) Math.toRadians(-state.yaw);
    EntityRenderState.LeashState line = new EntityRenderState.LeashState();
    line.offset = from.yRot(turn);
    line.start = center.add(line.offset);
    line.end = center.add(to.yRot(turn));
    line.startBlockLight = 12;
    line.endBlockLight = 12;
    line.slack = false;
    state.leashStates.add(line);
  }

  @Override
  public void submit(@NonNull State state, @NonNull PoseStack stack, @NonNull SubmitNodeCollector output, @NonNull CameraRenderState camera) {
    super.submit(state, stack, output, camera);
    stack.pushPose();
    stack.mulPose(Axis.YP.rotationDegrees(-state.yaw));
    stack.translate(0, 0, 1.18);
    stack.scale(1, -1, -1);
    output.submitModelPart(body, stack, MATERIAL, state.lightCoords, OverlayTexture.NO_OVERLAY, null, -1, null);
    stack.popPose();
  }

  /**
   * Render-only vehicle data.
   */
  public static final class State extends EntityRenderState {

    /**
     * Interpolated yaw in degrees.
     */
    private float yaw;
  }
}
