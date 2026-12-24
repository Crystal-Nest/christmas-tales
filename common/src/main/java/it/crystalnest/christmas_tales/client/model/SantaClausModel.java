package it.crystalnest.christmas_tales.client.model;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.client.animation.SantaClausAnimations;
import it.crystalnest.christmas_tales.client.animation.SeatedPose;
import it.crystalnest.christmas_tales.client.renderer.SantaClausRenderState;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

/**
 * Santa Claus model with separate standing, walking and seated rigs.
 */
public final class SantaClausModel extends EntityModel<SantaClausRenderState> {

  /**
   * Right trouser leg bone name.
   */
  private static final String RIGHT_TROUSER_LEG = "right_trouser_leg";

  /**
   * Left trouser leg bone name.
   */
  private static final String LEFT_TROUSER_LEG = "left_trouser_leg";

  /**
   * Model layer containing the supplied rigs.
   */
  public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "santa_claus"), "main");

  /**
   * Exported rig used for the idle pose.
   */
  private final ModelPart idleRig;

  /**
   * Exported rig used for the walk pose.
   */
  private final ModelPart walkRig;

  /**
   * Walk keyframes bound to their original rig.
   */
  private final KeyframeAnimation walk;

  /**
   * Exported rig used for the seated pose.
   */
  private final ModelPart seatedRig;

  /**
   * Seated idle and rein animation.
   */
  private final SeatedPose passenger;

  /**
   * @param root baked root containing the exported rigs.
   */
  public SantaClausModel(ModelPart root) {
    super(root);
    idleRig = root.getChild("idle");
    walkRig = root.getChild("walk");
    walk = SantaClausAnimations.WALK.bake(walkRig);
    seatedRig = root.getChild("seated");
    passenger = new SeatedPose(seatedRig);
  }

  /**
   * Creates the exported geometry with its shared 128 by 128 texture mapping.
   *
   * @return model layer for all supported poses.
   */
  public static LayerDefinition createBodyLayer() {
    MeshDefinition meshDefinition = new MeshDefinition();
    addIdleRig(meshDefinition.getRoot().addOrReplaceChild("idle", CubeListBuilder.create(), PartPose.ZERO));
    addWalkRig(meshDefinition.getRoot().addOrReplaceChild("walk", CubeListBuilder.create(), PartPose.ZERO));
    addSeatedRig(meshDefinition.getRoot().addOrReplaceChild("seated", CubeListBuilder.create(), PartPose.ZERO));
    return LayerDefinition.create(meshDefinition, 128, 128);
  }

  /**
   * Adds the torso, head, hat and beard shared by all three poses.
   *
   * @param parent root of the current pose.
   * @param y vertical pivot of the pose in model pixels.
   * @return torso group to which the arms attach.
   */
  private static PartDefinition addUpperBody(PartDefinition parent, float y) {
    PartDefinition santa = parent.addOrReplaceChild("santa", CubeListBuilder.create(), PartPose.offset(2.0F, y, -1.0F));
    PartDefinition body = santa.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(-2.0F, 0.0F, 0.0F));
    PartDefinition group = body.addOrReplaceChild(
      "group",
      CubeListBuilder.create()
        .texOffs(0, 15).addBox(-4.0F, -7.0F, -2.0F, 8.0F, 12.0F, 8.0F, CubeDeformation.NONE)
        .texOffs(38, 33).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 8.0F, 2.0F, CubeDeformation.NONE),
      PartPose.offset(0.0F, 0.0F, 0.0F)
    );
    PartDefinition head = group.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -12.0F, 2.0F, -0.1309F, 0.0F, 0.0F));
    head.addOrReplaceChild(
      "face_and_hat",
      CubeListBuilder.create()
        .texOffs(64, 31).addBox(-0.8F, -0.3F, -3.8F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
        .texOffs(64, 27).addBox(-0.8F, -9.3F, 5.2F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
        .texOffs(32, 63).addBox(-2.0F, -10.0F, 2.0F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE)
        .texOffs(44, 0).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 4.0F, 6.0F, CubeDeformation.NONE)
        .texOffs(32, 15).addBox(-5.0F, -5.0F, -3.0F, 10.0F, 2.0F, 10.0F, CubeDeformation.NONE)
        .texOffs(0, 37).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
      PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1309F, 0.0F, 0.0F)
    );
    head.addOrReplaceChild(
      "beard",
      CubeListBuilder.create()
        .texOffs(48, 63).addBox(-3.0F, 0.1522F, -4.2346F, 6.0F, 3.0F, 2.0F, CubeDeformation.NONE)
        .texOffs(0, 0).addBox(-5.0F, 2.0F, -8.0F, 10.0F, 3.0F, 12.0F, CubeDeformation.NONE),
      PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.0F, 0.0F)
    );
    return group;
  }

  /**
   * Adds the standing geometry with shoulder and hip pivots for procedural motion.
   *
   * @param parent root containing this pose's parts.
   */
  private static void addIdleRig(PartDefinition parent) {
    PartDefinition group = addUpperBody(parent, 6.9F);
    group.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(32, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(-6.0F, -7.0F, 4.0F));
    group.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(48, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(6.0F, -7.0F, 4.0F));
    PartDefinition rightLeg = parent.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create(), PartPose.offset(-2F, 12F, 2.4F));
    rightLeg.addOrReplaceChild(RIGHT_TROUSER_LEG, CubeListBuilder.create().texOffs(16, 53).addBox(-2F, 0F, -2F, 4F, 12F, 4F), PartPose.ZERO);
    PartDefinition leftLeg = parent.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create(), PartPose.offset(2F, 12F, 2.4F));
    leftLeg.addOrReplaceChild(LEFT_TROUSER_LEG, CubeListBuilder.create().texOffs(0, 53).addBox(-2F, 0F, -2F, 4F, 12F, 4F), PartPose.ZERO);
  }

  /**
   * Adds the unmodified walk geometry and pivots from Blockbench.
   *
   * @param parent root containing this pose's parts.
   */
  private static void addWalkRig(PartDefinition parent) {
    PartDefinition group = addUpperBody(parent, 6.96F);
    group.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(32, 45).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(-6.0F, -9.0F, 4.0F));
    group.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(48, 45).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(6.0F, -9.0F, 4.0F));
    PartDefinition rightLeg = parent.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, 12.0F, 2.5F, -0.3054F, 0.0F, 0.0F));
    rightLeg.addOrReplaceChild(RIGHT_TROUSER_LEG, CubeListBuilder.create().texOffs(16, 53).addBox(-2.0F, 1.0569F, -2.6244F, 4.0F, 12.0F, 4.0F, new CubeDeformation(-0.05F)), PartPose.offsetAndRotation(0.0F, -1.1809F, 0.1331F, 0.3054F, 0.0F, 0.0F));
    PartDefinition leftLeg = parent.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, 11.3F, 3.0F, -0.3054F, 0.0F, 0.0F));
    leftLeg.addOrReplaceChild(LEFT_TROUSER_LEG, CubeListBuilder.create().texOffs(0, 53).addBox(-2.0F, 1.0569F, -2.6244F, 4.0F, 12.0F, 4.0F, new CubeDeformation(-0.05F)), PartPose.offsetAndRotation(0.0F, -0.3629F, -0.1333F, 0.3054F, 0.0F, 0.0F));
  }

  /**
   * Adds the unmodified seated geometry and pivots from Blockbench.
   *
   * @param parent root containing this pose's parts.
   */
  private static void addSeatedRig(PartDefinition parent) {
    PartDefinition group = addUpperBody(parent, 13.96F);
    PartDefinition rightArm = group.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create(), PartPose.offset(-6.0F, -9.0F, 4.0F));
    rightArm.addOrReplaceChild("right_sleeve", CubeListBuilder.create().texOffs(32, 45).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 1.0F, 0.9F, -0.7854F, 0.0F, 0.0F));
    PartDefinition leftArm = group.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create(), PartPose.offset(6.0F, -9.0F, 4.0F));
    leftArm.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(48, 45).addBox(1.0F, 0.0F, -1.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.0F, 2.0F, -1.0F, -0.829F, 0.0F, 0.0F));
    PartDefinition rightLeg = parent.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, 12.0F, 2.5F, -0.3054F, 0.0F, 0.0F));
    rightLeg.addOrReplaceChild(
      RIGHT_TROUSER_LEG,
      CubeListBuilder.create()
        .texOffs(16, 53).addBox(-1.2005F, 4.6633F, 4.4717F, 4.0F, 12.0F, 4.0F, new CubeDeformation(-0.05F)),
      PartPose.offsetAndRotation(0.0F, -1.1809F, 0.1331F, -0.7734F, 0.1536F, 0.1555F)
    );
    PartDefinition leftLeg = parent.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, 11.3F, 3.0F, -0.3054F, 0.0F, 0.0F));
    leftLeg.addOrReplaceChild(
      LEFT_TROUSER_LEG,
      CubeListBuilder.create()
        .texOffs(0, 53).addBox(-2.9561F, 4.625F, 4.4717F, 4.0F, 12.0F, 4.0F, new CubeDeformation(-0.05F)),
      PartPose.offsetAndRotation(0.0F, -0.3629F, -0.1333F, -0.7681F, -0.1841F, -0.1872F)
    );
  }

  @Override
  public void setupAnim(@NonNull SantaClausRenderState state) {
    super.setupAnim(state);
    seatedRig.visible = state.seated;
    walkRig.visible = !state.seated && state.walkAnimationState.isStarted();
    idleRig.visible = !state.seated && !walkRig.visible;
    if (state.seated) {
      passenger.apply(state.ageInTicks, state.flying, state.gestureSeed);
    } else {
      ModelPart group = (walkRig.visible ? walkRig : idleRig).getChild("santa").getChild("body").getChild("group");
      ModelPart head = group.getChild("head");
      if (walkRig.visible) {
        walk.apply(state.walkAnimationState, state.ageInTicks, 1.3F);
      } else {
        float breath = Mth.sin(state.ageInTicks * 0.08F) * 0.075F;
        group.y += breath * 3.5F;
        head.xRot += breath * 0.35F;
        group.getChild(PartNames.RIGHT_ARM).xRot = breath;
        group.getChild(PartNames.LEFT_ARM).xRot = breath;
      }
      head.yRot += state.yRot * Mth.DEG_TO_RAD;
      head.xRot += state.xRot * Mth.DEG_TO_RAD;
    }
  }
}
