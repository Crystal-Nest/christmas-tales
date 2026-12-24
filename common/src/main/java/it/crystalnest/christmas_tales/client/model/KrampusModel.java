package it.crystalnest.christmas_tales.client.model;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.client.animation.KrampusAnimations;
import it.crystalnest.christmas_tales.client.renderer.KrampusRenderState;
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
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

import java.util.Set;

/**
 * Krampus model with separate locomotion and attack rigs.
 */
public final class KrampusModel extends EntityModel<KrampusRenderState> {

  /**
   * Model layer containing the supplied rigs.
   */
  public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "krampus"), "main");

  /**
   * Shared standing rig for idle and walking poses.
   */
  private final ModelPart standingRig;

  /**
   * Walk keyframes bound to their original rig.
   */
  private final KeyframeAnimation walk;

  /**
   * Geometry shared by the two attack exports.
   */
  private final ModelPart attackRig;

  /**
   * Close attack bound to the attack geometry.
   */
  private final KeyframeAnimation melee;

  /**
   * Coal throw bound to the attack geometry.
   */
  private final KeyframeAnimation ranged;

  /**
   * @param root baked root containing the exported rigs.
   */
  public KrampusModel(ModelPart root) {
    super(root);
    attackRig = root.getChild("attack");
    melee = KrampusAnimations.MELEE.bake(attackRig);
    ranged = KrampusAnimations.RANGED.bake(attackRig);
    standingRig = root.getChild("standing");
    walk = KrampusAnimations.WALK.bake(standingRig);
  }

  /**
   * Creates the exported geometry with its shared 128 by 128 texture mapping.
   *
   * @return model layer for all supported poses.
   */
  public static LayerDefinition createBodyLayer() {
    MeshDefinition meshDefinition = new MeshDefinition();
    addCharacterRig(meshDefinition.getRoot().addOrReplaceChild("standing", CubeListBuilder.create(), PartPose.ZERO));
    addAttackRig(meshDefinition.getRoot().addOrReplaceChild("attack", CubeListBuilder.create(), PartPose.ZERO));
    return LayerDefinition.create(meshDefinition, 128, 128);
  }

  /**
   * Adds the textured character geometry shared by both animations.
   *
   * @param parent root containing this pose's parts.
   */
  private static void addCharacterRig(PartDefinition parent) {
    PartDefinition root = parent.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.4F, 24.0F, -0.5F, 0.0F, 1.5708F, 0.0F));
    PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(9.5F, -33.1F, -0.3F, 0.0F, 0.0F, 0.2182F));
    head.addOrReplaceChild("face", CubeListBuilder.create().texOffs(0, 46).addBox(-1.0F, -9.0F, -2.0F, 6.0F, 9.0F, 6.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.5474F, -0.8329F, -1.0F, 0.0F, 0.0F, 0.2618F));
    PartDefinition tongue = head.addOrReplaceChild(PartNames.TONGUE, CubeListBuilder.create(), PartPose.offset(3.4526F, -0.8329F, 0.0F));
    // The entity cutout draws both sides of this flat tongue. Emit just one surface.
    tongue.addOrReplaceChild("tongue_surface", CubeListBuilder.create().texOffs(0, 65).addBox(0.1742F, -0.6187F, -1.0F, 0.0F, 9.0F, 2.0F, Set.of(Direction.WEST)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1309F));
    PartDefinition leftHorn = head.addOrReplaceChild("left_horn", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0526F, -2.5329F, -0.5F, 0.0F, -0.1745F, 0.0F));
    leftHorn.addOrReplaceChild("left_horn_tip", CubeListBuilder.create().texOffs(18, 64).addBox(5.0384F, 3.8553F, 1.4096F, 6.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(6.5916F, -0.7989F, -0.2F, 0.0F, 0.0F, -1.789F));
    leftHorn.addOrReplaceChild("left_horn_middle", CubeListBuilder.create().texOffs(56, 18).addBox(3.2987F, -3.5232F, 1.4096F, 7.0F, 2.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(4.6643F, 1.0001F, -0.2F, 0.0F, 0.0F, -0.7418F));
    leftHorn.addOrReplaceChild("left_horn_base", CubeListBuilder.create().texOffs(64, 51).addBox(2.0F, -9.0F, 2.0F, 5.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.6F, 2.7F, -0.8F, 0.0F, 0.0F, 0.2618F));
    PartDefinition rightHorn = head.addOrReplaceChild("right_horn", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0526F, -2.4329F, -2.4F, 0.0F, 0.1745F, 0.0F));
    rightHorn.addOrReplaceChild("right_horn_tip", CubeListBuilder.create().texOffs(34, 64).addBox(5.0384F, 3.8553F, 0.5904F, 6.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(6.0916F, -0.8989F, -0.9F, 0.0F, 0.0F, -1.789F));
    rightHorn.addOrReplaceChild("right_horn_middle", CubeListBuilder.create().texOffs(0, 61).addBox(3.2987F, -3.5232F, 0.5904F, 7.0F, 2.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(4.1643F, 0.9001F, -0.9F, 0.0F, 0.0F, -0.7418F));
    rightHorn.addOrReplaceChild("right_horn_base", CubeListBuilder.create().texOffs(64, 55).addBox(2.0F, -9.0F, 0.0F, 5.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.1F, 2.6F, -0.3F, 0.0F, 0.0F, 0.2618F));
    PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(3.0F, -21.0F, -0.1F));
    body.addOrReplaceChild("fur_1", CubeListBuilder.create().texOffs(4, 65).addBox(-0.1802F, -1.3175F, -1.1268F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.0F, -14.3F, -0.5F, -2.1531F, -1.2262F, 1.8541F));
    body.addOrReplaceChild("fur_2", CubeListBuilder.create().texOffs(4, 65).addBox(-0.3087F, -0.437F, -0.8058F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.0F, -15.0F, -3.0F, 0.1428F, -0.595F, 0.2725F));
    body.addOrReplaceChild("fur_3", CubeListBuilder.create().texOffs(4, 65).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, -15.0F, -2.0F, 0.712F, -0.5444F, -0.2589F));
    body.addOrReplaceChild("fur_4", CubeListBuilder.create().texOffs(4, 65).addBox(-1.3996F, -0.9833F, -1.0091F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, -15.0F, 1.0F, 0.1739F, 0.0151F, 0.045F));
    body.addOrReplaceChild("fur_5", CubeListBuilder.create().texOffs(4, 65).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.0F, -14.0F, 3.0F, -0.1739F, -0.0151F, -0.0859F));
    body.addOrReplaceChild(
      "fur_6",
      CubeListBuilder.create()
        .texOffs(0, 26).addBox(-10.0514F, -24.1781F, 11.0F, 7.0F, 10.0F, 10.0F, CubeDeformation.NONE)
        .texOffs(0, 0).addBox(-3.0515F, -25.1781F, 10.0F, 8.0F, 14.0F, 12.0F, CubeDeformation.NONE),
      PartPose.offsetAndRotation(-4.0F, 11.0F, -16.0F, 0.0F, 0.0F, 0.2618F)
    );
    PartDefinition leftArm = body.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(34, 26).addBox(-1.6378F, 0.1473F, -2.0F, 4.0F, 20.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(4.0F, -10.8F, 8.0F));
    PartDefinition leftFinger1 = leftArm.addOrReplaceChild("left_finger_1", CubeListBuilder.create().texOffs(24, 68).addBox(0.0622F, -0.0527F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(2.3F, 18.2F, -2.0F));
    PartDefinition leftFinger1Tip = leftFinger1.addOrReplaceChild("left_finger_1_tip", CubeListBuilder.create(), PartPose.offset(0.7F, 3.0F, 0.0F));
    leftFinger1Tip.addOrReplaceChild("left_first_claw", CubeListBuilder.create().texOffs(32, 68).addBox(-0.8222F, -0.3544F, -0.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.2F, 0.1F, 0.0F, 0.0F, 0.48F));
    PartDefinition leftFinger2 = leftArm.addOrReplaceChild("left_finger_2", CubeListBuilder.create(), PartPose.offset(0.0F, 18.2F, -2.0F));
    leftFinger2.addOrReplaceChild("left_second_digit", CubeListBuilder.create().texOffs(40, 68).addBox(-0.1378F, -0.0527F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4835F, 3.1416F));
    PartDefinition leftFinger2Tip = leftFinger2.addOrReplaceChild("left_finger_2_tip", CubeListBuilder.create(), PartPose.offset(-0.1F, 2.7F, -0.3F));
    leftFinger2Tip.addOrReplaceChild("left_second_claw", CubeListBuilder.create().texOffs(44, 68).addBox(-0.2292F, -0.5286F, -3.5349F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(3.1F, 0.2F, 0.0F, 1.758F, 1.0836F, 1.7367F));
    PartDefinition leftFinger3 = leftArm.addOrReplaceChild("left_finger_3", CubeListBuilder.create().texOffs(12, 65).addBox(0.0622F, -0.0527F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(2.3F, 18.2F, 0.0F));
    PartDefinition leftFinger3Tip = leftFinger3.addOrReplaceChild("left_finger_3_tip", CubeListBuilder.create(), PartPose.offset(0.7F, 3.9F, 0.0F));
    leftFinger3Tip.addOrReplaceChild("left_third_claw", CubeListBuilder.create().texOffs(66, 64).addBox(-0.7378F, -0.3527F, -0.3F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.2F, -0.2F, 0.0F, 0.0F, 0.48F));
    PartDefinition leftFinger4 = leftArm.addOrReplaceChild("left_finger_4", CubeListBuilder.create().texOffs(28, 68).addBox(-0.1378F, -0.0527F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(2.5F, 18.2F, 2.0F));
    PartDefinition leftFinger4Tip = leftFinger4.addOrReplaceChild("left_finger_4_tip", CubeListBuilder.create(), PartPose.offset(0.5F, 2.9F, 0.0F));
    leftFinger4Tip.addOrReplaceChild("left_fourth_claw", CubeListBuilder.create().texOffs(36, 68).addBox(-0.6837F, -0.0883F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.48F));
    PartDefinition rightArm = body.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(40, 0).addBox(-1.6378F, -0.0527F, -2.2F, 4.0F, 20.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(4.0F, -10.6F, -7.8F));
    PartDefinition rightFinger1 = rightArm.addOrReplaceChild("right_finger_1", CubeListBuilder.create().texOffs(4, 69).addBox(0.1622F, -0.1527F, 0.1F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(2.2F, 18.1F, 1.2F));
    PartDefinition rightFinger1Tip = rightFinger1.addOrReplaceChild("right_finger_1_tip", CubeListBuilder.create(), PartPose.offset(-0.2F, 2.8F, 0.5F));
    rightFinger1Tip.addOrReplaceChild("right_first_claw", CubeListBuilder.create().texOffs(12, 70).addBox(-0.6837F, -0.0883F, -0.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.48F));
    PartDefinition rightFinger2 = rightArm.addOrReplaceChild("right_finger_2", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 1.8F));
    rightFinger2.addOrReplaceChild("right_second_digit", CubeListBuilder.create().texOffs(66, 69).addBox(-0.1378F, -0.0527F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4835F, 3.1416F));
    PartDefinition rightFinger2Tip = rightFinger2.addOrReplaceChild("right_finger_2_tip", CubeListBuilder.create(), PartPose.offset(0.0F, 2.9F, 0.8F));
    rightFinger2Tip.addOrReplaceChild(
      "right_second_claw",
      CubeListBuilder.create()
        .texOffs(8, 69).addBox(-0.671F, -0.2986F, 2.5784F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)),
      PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, -1.758F, -1.0836F, 1.7367F)
    );
    PartDefinition rightFinger3 = rightArm.addOrReplaceChild("right_finger_3", CubeListBuilder.create().texOffs(16, 68).addBox(0.0622F, -0.0527F, -0.6F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(2.3F, 18.0F, -0.1F));
    PartDefinition rightFinger3Tip = rightFinger3.addOrReplaceChild("right_finger_3_tip", CubeListBuilder.create(), PartPose.offset(0.7F, 3.7F, -0.1F));
    rightFinger3Tip.addOrReplaceChild("right_third_claw", CubeListBuilder.create().texOffs(20, 68).addBox(-0.7378F, -0.3527F, -0.3F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.4F, -0.2F, 0.0F, 0.0F, 0.48F));
    PartDefinition rightFinger4 = rightArm.addOrReplaceChild("right_finger_4", CubeListBuilder.create().texOffs(70, 22).addBox(-0.0378F, -0.0527F, -0.6F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(2.4F, 18.0F, -2.1F));
    PartDefinition rightFinger4Tip = rightFinger4.addOrReplaceChild("right_finger_4_tip", CubeListBuilder.create(), PartPose.offset(0.6F, 3.0F, -0.1F));
    rightFinger4Tip.addOrReplaceChild("right_fourth_claw", CubeListBuilder.create().texOffs(70, 26).addBox(-0.8222F, -0.3544F, -0.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.2F, 0.1F, 0.0F, 0.0F, 0.48F));
    PartDefinition rightLeg = root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(44, 51).addBox(0.0F, 0.0F, -2.6F, 5.0F, 8.0F, 5.0F, new CubeDeformation(-0.01F)), PartPose.offset(-1.0F, -21.0F, -3.5F));
    PartDefinition rightShin = rightLeg.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(50, 24).addBox(-4.0F, 0.0F, -1.0F, 5.0F, 9.0F, 5.0F, new CubeDeformation(-0.02F)), PartPose.offset(0.0F, 8.0F, -1.6F));
    rightShin.addOrReplaceChild("right_hoof", CubeListBuilder.create().texOffs(56, 9).addBox(0.0F, 0.0F, -1.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(-0.03F)), PartPose.offset(0.0F, 9.0F, 0.0F));
    PartDefinition leftLeg = root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(50, 38).addBox(-4.0F, 0.0F, -2.2F, 5.0F, 8.0F, 5.0F, new CubeDeformation(-0.01F)), PartPose.offset(3.0F, -21.0F, 3.1F));
    PartDefinition leftShin = leftLeg.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(24, 50).addBox(-4.0F, 0.0F, 3.0F, 5.0F, 9.0F, 5.0F, new CubeDeformation(-0.02F)), PartPose.offset(-4.0F, 8.0F, -5.2F));
    leftShin.addOrReplaceChild("left_hoof", CubeListBuilder.create().texOffs(56, 0).addBox(0.0F, 0.0F, 3.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(-0.03F)), PartPose.offset(0.0F, 9.0F, 0.0F));
    PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 46).addBox(-2.0F, -2.0F, -1.4F, 3.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(-1.0F, -22.0F, 0.3F));
    PartDefinition tailBase = tail.addOrReplaceChild("tail_base", CubeListBuilder.create(), PartPose.offset(-1.0F, 0.0F, 0.1F));
    tailBase.addOrReplaceChild("tail_base_fur", CubeListBuilder.create().texOffs(64, 59).addBox(-2.0237F, -0.2164F, -1.5F, 2.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2182F));
    PartDefinition tailMiddle = tailBase.addOrReplaceChild("tail_middle", CubeListBuilder.create(), PartPose.offset(-1.0F, 3.0F, 0.0F));
    tailMiddle.addOrReplaceChild("tail_middle_fur", CubeListBuilder.create().texOffs(58, 64).addBox(-2.0F, 0.0F, -1.5F, 2.0F, 7.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
    PartDefinition tailTip = tailMiddle.addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offset(-5.0F, 5.0F, 0.0F));
    tailTip.addOrReplaceChild("tail_tip_fur", CubeListBuilder.create().texOffs(50, 64).addBox(-0.372F, 0.1881F, -1.5F, 2.0F, 10.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(-0.1F, -1.0F, 0.0F, 0.0F, 0.0F, 0.9599F));
  }

  /**
   * Adds the shared attack geometry and preserves the single flat tongue surface.
   *
   * @param parent attack rig root.
   */
  private static void addAttackRig(PartDefinition parent) {
    PartDefinition root = parent.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.4F, 24.0F, -0.5F, 0.0F, 1.5708F, 0.0F));
    PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(2.0F, -22.0F, -0.1F));
    body.addOrReplaceChild("fur_1", CubeListBuilder.create().texOffs(4, 65).addBox(-0.1802F, -1.3175F, -1.1268F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.0F, -13.3F, -0.5F, -2.1531F, -1.2262F, 1.8541F));
    body.addOrReplaceChild("fur_2", CubeListBuilder.create().texOffs(4, 65).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.0F, -13.0F, 3.0F, -0.1739F, -0.0151F, -0.0859F));
    body.addOrReplaceChild("fur_3", CubeListBuilder.create().texOffs(4, 65).addBox(-1.3996F, -0.9833F, -1.0091F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.0F, -14.0F, 1.0F, 0.1739F, 0.0151F, 0.045F));
    body.addOrReplaceChild("fur_4", CubeListBuilder.create().texOffs(4, 65).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.0F, -14.0F, -2.0F, 0.712F, -0.5444F, -0.2589F));
    body.addOrReplaceChild("fur_5", CubeListBuilder.create().texOffs(4, 65).addBox(-0.3087F, -0.437F, -0.8058F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.0F, -14.0F, -3.0F, 0.1428F, -0.595F, 0.2725F));
    body.addOrReplaceChild(
      "fur_6",
      CubeListBuilder.create()
        .texOffs(0, 26).addBox(-10.0514F, -24.1781F, 11.0F, 7.0F, 10.0F, 10.0F, CubeDeformation.NONE)
        .texOffs(0, 0).addBox(-3.0515F, -25.1781F, 10.0F, 8.0F, 14.0F, 12.0F, CubeDeformation.NONE),
      PartPose.offsetAndRotation(-3.0F, 12.0F, -16.0F, 0.0F, 0.0F, 0.2618F)
    );
    PartDefinition leftArm = body.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(34, 26).addBox(-1.6378F, 0.1473F, -2.0F, 4.0F, 20.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(5.0F, -9.8F, 8.0F));
    PartDefinition leftFinger1 = leftArm.addOrReplaceChild("left_finger_1", CubeListBuilder.create().texOffs(24, 68).addBox(-0.6378F, 0.1473F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(3.0F, 18.0F, -2.0F));
    PartDefinition leftFinger1Tip = leftFinger1.addOrReplaceChild("left_finger_1_tip", CubeListBuilder.create(), PartPose.offset(0.0F, 3.4F, 0.1F));
    leftFinger1Tip.addOrReplaceChild("left_first_claw", CubeListBuilder.create().texOffs(32, 68).addBox(-0.8222F, -0.3544F, -0.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.48F));
    PartDefinition leftFinger2 = leftArm.addOrReplaceChild("left_finger_2", CubeListBuilder.create(), PartPose.offset(0.0F, 18.2F, -2.0F));
    leftFinger2.addOrReplaceChild("left_second_digit", CubeListBuilder.create().texOffs(40, 68).addBox(-0.1378F, -0.0527F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 1.4835F, 3.1416F));
    PartDefinition leftFinger2Tip = leftFinger2.addOrReplaceChild("left_finger_2_tip", CubeListBuilder.create(), PartPose.offset(-0.2F, 2.9F, -0.3F));
    leftFinger2Tip.addOrReplaceChild("left_second_claw", CubeListBuilder.create().texOffs(44, 68).addBox(-0.4766F, -0.3998F, -0.347F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.758F, 1.0836F, 1.7367F));
    PartDefinition leftFinger3 = leftArm.addOrReplaceChild("left_finger_3", CubeListBuilder.create().texOffs(12, 65).addBox(0.0622F, -0.0527F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(2.3F, 18.2F, 0.0F));
    PartDefinition leftFinger3Tip = leftFinger3.addOrReplaceChild("left_finger_3_tip", CubeListBuilder.create(), PartPose.offset(0.7F, 4.1F, -0.2F));
    leftFinger3Tip.addOrReplaceChild("left_third_claw", CubeListBuilder.create().texOffs(66, 64).addBox(-0.7378F, -0.3527F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.2F, 0.0F, 0.0F, 0.48F));
    PartDefinition leftFinger4 = leftArm.addOrReplaceChild("left_finger_4", CubeListBuilder.create().texOffs(28, 68).addBox(0.3622F, -0.0527F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(2.0F, 18.2F, 2.0F));
    PartDefinition leftFinger4Tip = leftFinger4.addOrReplaceChild("left_finger_4_tip", CubeListBuilder.create(), PartPose.offset(1.0F, 2.9F, 0.0F));
    leftFinger4Tip.addOrReplaceChild("left_fourth_claw", CubeListBuilder.create().texOffs(36, 68).addBox(-0.6837F, -0.0883F, -0.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.2F, 0.0F, 0.0F, 0.48F));
    PartDefinition rightArm = body.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(40, 0).addBox(-1.6378F, -0.0527F, -2.2F, 4.0F, 20.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(5.0F, -9.6F, -7.8F));
    PartDefinition rightFinger1 = rightArm.addOrReplaceChild("right_finger_1", CubeListBuilder.create().texOffs(4, 69).addBox(2.3622F, -0.1527F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 18.1F, 1.8F));
    PartDefinition rightFinger1Tip = rightFinger1.addOrReplaceChild("right_finger_1_tip", CubeListBuilder.create(), PartPose.offset(3.0F, 2.8F, -0.1F));
    rightFinger1Tip.addOrReplaceChild("right_first_claw", CubeListBuilder.create().texOffs(12, 70).addBox(-0.6837F, -0.0883F, -0.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.48F));
    PartDefinition rightFinger2 = rightArm.addOrReplaceChild("right_finger_2", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 1.8F));
    rightFinger2.addOrReplaceChild("right_second_digit", CubeListBuilder.create().texOffs(66, 69).addBox(-0.1378F, -0.0527F, -0.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, -1.4835F, 3.1416F));
    PartDefinition rightFinger2Tip = rightFinger2.addOrReplaceChild("right_finger_2_tip", CubeListBuilder.create(), PartPose.offset(3.0F, 2.9F, 0.8F));
    rightFinger2Tip.addOrReplaceChild(
      "right_second_claw",
      CubeListBuilder.create()
        .texOffs(8, 69).addBox(-0.671F, -0.2986F, 2.5784F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)),
      PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.758F, -1.0836F, 1.7367F)
    );
    PartDefinition rightFinger3 = rightArm.addOrReplaceChild("right_finger_3", CubeListBuilder.create().texOffs(16, 68).addBox(2.3622F, -0.2527F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 18.2F, -0.2F));
    PartDefinition rightFinger3Tip = rightFinger3.addOrReplaceChild("right_finger_3_tip", CubeListBuilder.create(), PartPose.offset(3.0F, 3.9F, -0.2F));
    rightFinger3Tip.addOrReplaceChild("right_third_claw", CubeListBuilder.create().texOffs(20, 68).addBox(-0.7378F, -0.3527F, -0.3F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.48F));
    PartDefinition rightFinger4 = rightArm.addOrReplaceChild("right_finger_4", CubeListBuilder.create().texOffs(70, 22).addBox(2.3622F, -0.2527F, -2.5F, 1.0F, 3.0F, 1.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 18.2F, -0.2F));
    PartDefinition rightFinger4Tip = rightFinger4.addOrReplaceChild("right_finger_4_tip", CubeListBuilder.create(), PartPose.offset(3.0F, 3.0F, -1.9F));
    rightFinger4Tip.addOrReplaceChild("right_fourth_claw", CubeListBuilder.create().texOffs(70, 26).addBox(-0.8222F, -0.3544F, -0.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.48F));
    PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(7.5F, -11.1F, -0.2F, 0.0F, 0.0F, 0.2182F));
    head.addOrReplaceChild("face", CubeListBuilder.create().texOffs(0, 46).addBox(-1.0F, -9.0F, -2.0F, 6.0F, 9.0F, 6.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.5474F, -0.8329F, -1.0F, 0.0F, 0.0F, 0.2618F));
    PartDefinition tongue = head.addOrReplaceChild(PartNames.TONGUE, CubeListBuilder.create(), PartPose.offset(2.4763F, -0.6164F, 0.0F));
    tongue.addOrReplaceChild("tongue_surface", CubeListBuilder.create().texOffs(0, 65).addBox(1.1704F, -0.7059F, -1.0F, 0.0F, 9.0F, 2.0F, Set.of(Direction.WEST)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1309F));
    PartDefinition leftHorn = head.addOrReplaceChild("left_horn", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0526F, -2.5329F, -0.5F, 0.0F, -0.1745F, 0.0F));
    leftHorn.addOrReplaceChild("left_horn_tip", CubeListBuilder.create().texOffs(18, 64).addBox(5.0384F, 3.8553F, 1.4096F, 6.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(6.5916F, -0.7989F, -0.2F, 0.0F, 0.0F, -1.789F));
    leftHorn.addOrReplaceChild("left_horn_middle", CubeListBuilder.create().texOffs(56, 18).addBox(3.2987F, -3.5232F, 1.4096F, 7.0F, 2.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(4.6643F, 1.0001F, -0.2F, 0.0F, 0.0F, -0.7418F));
    leftHorn.addOrReplaceChild("left_horn_base", CubeListBuilder.create().texOffs(64, 51).addBox(2.0F, -9.0F, 2.0F, 5.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.6F, 2.7F, -0.8F, 0.0F, 0.0F, 0.2618F));
    PartDefinition rightHorn = head.addOrReplaceChild("right_horn", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0526F, -2.4329F, -2.4F, 0.0F, 0.1745F, 0.0F));
    rightHorn.addOrReplaceChild("right_horn_tip", CubeListBuilder.create().texOffs(34, 64).addBox(5.0384F, 3.8553F, 0.5904F, 6.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(6.0916F, -0.8989F, -0.9F, 0.0F, 0.0F, -1.789F));
    rightHorn.addOrReplaceChild("right_horn_middle", CubeListBuilder.create().texOffs(0, 61).addBox(3.2987F, -3.5232F, 0.5904F, 7.0F, 2.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(4.1643F, 0.9001F, -0.9F, 0.0F, 0.0F, -0.7418F));
    rightHorn.addOrReplaceChild("right_horn_base", CubeListBuilder.create().texOffs(64, 55).addBox(2.0F, -9.0F, 0.0F, 5.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-3.1F, 2.6F, -0.3F, 0.0F, 0.0F, 0.2618F));
    PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 46).addBox(-2.0F, -2.0F, -1.4F, 3.0F, 2.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(-3.0F, 0.0F, 0.4F));
    PartDefinition tailBase = tail.addOrReplaceChild("tail_base", CubeListBuilder.create(), PartPose.offset(-1.0F, 0.0F, 0.1F));
    tailBase.addOrReplaceChild("tail_base_fur", CubeListBuilder.create().texOffs(64, 59).addBox(-2.0237F, -0.2164F, -1.5F, 2.0F, 3.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2182F));
    PartDefinition tailMiddle = tailBase.addOrReplaceChild("tail_middle", CubeListBuilder.create(), PartPose.offset(-1.0F, 3.0F, 0.0F));
    tailMiddle.addOrReplaceChild("tail_middle_fur", CubeListBuilder.create().texOffs(58, 64).addBox(-2.0F, 0.0F, -1.5F, 2.0F, 7.0F, 2.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-2.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
    PartDefinition tailTip = tailMiddle.addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offset(-1.0F, 3.0F, 0.0F));
    tailTip.addOrReplaceChild("tail_tip_fur", CubeListBuilder.create().texOffs(50, 64).addBox(-0.372F, 0.1881F, -1.5F, 2.0F, 10.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(-4.1F, 1.0F, 0.0F, 0.0F, 0.0F, 0.9599F));
    PartDefinition rightLeg = root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(44, 51).addBox(1.0F, 0.0F, -2.6F, 5.0F, 8.0F, 5.0F, new CubeDeformation(-0.01F)), PartPose.offset(-2.0F, -21.0F, -3.5F));
    PartDefinition rightShin = rightLeg.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(50, 24).addBox(-3.0F, -11.0F, -1.0F, 5.0F, 9.0F, 5.0F, new CubeDeformation(-0.02F)), PartPose.offset(0.0F, 19.0F, -1.6F));
    rightShin.addOrReplaceChild("right_hoof", CubeListBuilder.create().texOffs(56, 9).addBox(0.0F, -4.0F, -1.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(-0.03F)), PartPose.offset(1.0F, 2.0F, 0.0F));
    PartDefinition leftLeg = root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(50, 38).addBox(1.0F, 0.0F, -2.2F, 5.0F, 8.0F, 5.0F, new CubeDeformation(-0.01F)), PartPose.offset(-2.0F, -21.0F, 3.1F));
    PartDefinition leftShin = leftLeg.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(24, 50).addBox(-3.0F, -11.0F, 3.0F, 5.0F, 9.0F, 5.0F, new CubeDeformation(-0.02F)), PartPose.offset(0.0F, 19.0F, -5.2F));
    leftShin.addOrReplaceChild("left_hoof", CubeListBuilder.create().texOffs(56, 0).addBox(0.0F, -4.0F, 3.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(-0.03F)), PartPose.offset(1.0F, 2.0F, 0.0F));
  }

  @Override
  public void setupAnim(@NonNull KrampusRenderState state) {
    super.setupAnim(state);
    attackRig.visible = state.meleeAnimationState.isStarted() || state.rangedAnimationState.isStarted();
    standingRig.visible = !attackRig.visible;
    if (state.meleeAnimationState.isStarted()) {
      melee.apply(state.meleeAnimationState, state.ageInTicks);
    } else if (state.rangedAnimationState.isStarted()) {
      // Hold the release pose for the first two ticks of projectile tracking.
      long elapsed = state.rangedAnimationState.getTimeInMillis(state.ageInTicks);
      long sample = elapsed <= 1200 ? elapsed : 1200 + Math.max(0, elapsed - 1300) * 1050 / 950;
      ranged.apply(sample, 1F);
    } else if (state.walkAnimationState.isStarted()) {
      walk.apply(state.walkAnimationState, state.ageInTicks, 1.3F);
    }
    ModelPart pelvis = (attackRig.visible ? attackRig : standingRig).getChild("root");
    ModelPart head = (attackRig.visible ? pelvis.getChild("body") : pelvis).getChild("head");
    if (standingRig.visible && !state.walkAnimationState.isStarted()) {
      ModelPart body = pelvis.getChild("body");
      float breath = Mth.sin(state.ageInTicks * 0.1F);
      body.y += breath * 0.39F;
      head.y += breath * 0.32F;
      head.zRot += breath * 0.035F;
      body.getChild(PartNames.RIGHT_ARM).zRot = breath * 0.075F;
      body.getChild(PartNames.LEFT_ARM).zRot = -breath * 0.075F;
    }
    head.yRot += Math.clamp(state.yRot, -45F, 45F) * Mth.DEG_TO_RAD;
    head.zRot += Math.clamp(state.xRot, -35F, 35F) * Mth.DEG_TO_RAD;
  }
}
