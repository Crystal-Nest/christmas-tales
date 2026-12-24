package it.crystalnest.christmas_tales.client.model;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.client.animation.ReindeerAnimations;
import it.crystalnest.christmas_tales.client.renderer.ReindeerRenderState;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

/**
 * Articulated model shared by adult and juvenile reindeer.
 */
public final class ReindeerModel extends EntityModel<ReindeerRenderState> {

  /**
   * Adult geometry layer.
   */
  public static final ModelLayerLocation ADULT_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "reindeer"), "main");

  /**
   * Juvenile geometry layer.
   */
  public static final ModelLayerLocation FAWN_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "fawn"), "main");

  /**
   * Rest cycle on the same bones used for locomotion.
   */
  private final KeyframeAnimation rest;

  /**
   * @param root baked geometry.
   * @param idle rest cycle matching the geometry.
   */
  public ReindeerModel(ModelPart root, AnimationDefinition idle) {
    super(root);
    rest = idle.bake(root);
  }

  /**
   * Builds the adult neutral pose with pivots at the top of each leg.<br>
   * Preserves the cuboid dimensions, UV coordinates, pivots and rotations from the Blockbench export.
   *
   * @return model layer with the original atlas dimensions.
   */
  public static LayerDefinition createAdultLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(-1.0F, 7.5F, 1.0F));
    PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.6F, -10.6F, -14.3F, 13.0F, 8.0F, 21.0F), PartPose.offset(0.6F, 7.1F, 4.3F));
    PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 45).addBox(-3.5F, -6.3619F, -3.1521F, 6.8F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -12.2206F, -13.516F, 0.3491F, 0.0F, 0.0F));
    PartDefinition collar = neck.addOrReplaceChild("collar", CubeListBuilder.create(), PartPose.offset(-0.6F, 2.1206F, 1.216F));
    collar.addOrReplaceChild("collar_band", CubeListBuilder.create().texOffs(1, 30).addBox(-5.0F, -5.6916F, -4.6643F, 11.0F, 6.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 1.8649F, 1.1475F, 0.5236F, 0.0F, 0.0F));
    PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(42, 29).addBox(-3.5F, -3.5979F, -10.8154F, 7.0F, 5.0F, 11.0F), PartPose.offsetAndRotation(-0.1F, -7.8794F, 2.584F, 0.3054F, 0.0F, 0.0F));
    PartDefinition leftEar = head.addOrReplaceChild("left_ear", CubeListBuilder.create(), PartPose.offset(-3.5F, -2.5535F, -0.7387F));
    leftEar.addOrReplaceChild("left_ear_blade", CubeListBuilder.create().texOffs(62, 61).addBox(-0.9136F, -2.4725F, -1.0003F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-0.5F, -0.6355F, -0.261F, 0.0F, 0.0F, -1.0472F));
    PartDefinition rightEar = head.addOrReplaceChild("right_ear", CubeListBuilder.create(), PartPose.offset(3.5F, -2.5535F, -0.7387F));
    rightEar.addOrReplaceChild("right_ear_blade", CubeListBuilder.create().texOffs(0, 63).addBox(-0.9524F, -2.9725F, -1.0003F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -0.5015F, -0.261F, 0.0F, 0.0F, 1.0472F));
    PartDefinition antler = head.addOrReplaceChild("antler", CubeListBuilder.create(), PartPose.offset(-0.5F, -6.9668F, 7.0438F));
    antler.addOrReplaceChild("left_antler_tine", CubeListBuilder.create().texOffs(12, 63).addBox(-1.9F, 0.1337F, -1.872F, 0.9F, 1.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.1405F, -6.4239F, -0.6109F, 0.0F, 0.0F));
    antler.addOrReplaceChild("right_antler_tine", CubeListBuilder.create().texOffs(6, 63).addBox(2.0F, -0.8653F, -1.8284F, 0.9F, 1.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.9338F, -7.0326F, -0.6109F, 0.0F, 0.0F));
    antler.addOrReplaceChild(
      "antler_beams",
      CubeListBuilder.create()
        .texOffs(58, 61).addBox(0.1F, -5.8217F, -0.8293F, 0.9F, 7.0F, 1.0F)
        .texOffs(54, 61).addBox(4.0F, -5.8217F, -0.8293F, 0.9F, 7.0F, 1.0F),
      PartPose.offsetAndRotation(-2.0F, 3.1184F, -7.4347F, -0.6109F, 0.0F, 0.0F)
    );
    head.addOrReplaceChild("rudolph_nose", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.1008F, -1.0484F, 3.0F, 2.0F, 2.0F), PartPose.offset(-0.5F, -3.5751F, -10.784F));
    PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(-0.1F, -10.1F, 5.7F));
    tail.addOrReplaceChild("tail_tuft", CubeListBuilder.create().texOffs(42, 61).addBox(-2.0F, -4.6173F, -0.9239F, 4.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3927F, 0.0F, 0.0F));
    root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(26, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(4.5F, 4.5F, -7.2F));
    root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(42, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-3.5F, 4.5F, -7.2F));
    root.addOrReplaceChild("back_left_leg", CubeListBuilder.create().texOffs(58, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(4.5F, 4.5F, 8.2F));
    root.addOrReplaceChild("back_right_leg", CubeListBuilder.create().texOffs(26, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-3.5F, 4.5F, 8.2F));
    return LayerDefinition.create(mesh, 128, 128);
  }

  /**
   * Builds the juvenile neutral pose with pivots at the top of each leg.<br>
   * Preserves the cuboid dimensions, UV coordinates, pivots and rotations from the Blockbench export.
   *
   * @return model layer with the original atlas dimensions.
   */
  public static LayerDefinition createFawnLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(-1.0F, 7.5F, 1.0F));
    PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(9, 7).addBox(-5.6F, -5.6F, -14.3F, 11.0F, 7.0F, 14.0F), PartPose.offset(0.6F, 7.1F, 4.3F));
    PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(2, 46).addBox(-2.6F, -8.6237F, -2.6374F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.2206F, -11.516F, 0.3491F, 0.0F, 0.0F));
    PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(45, 31).addBox(-3.0F, -2.3804F, -9.2287F, 6.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(-0.1F, -9.7713F, 2.6949F, 0.3054F, 0.0F, 0.0F));
    PartDefinition antlers = head.addOrReplaceChild("antlers", CubeListBuilder.create(), PartPose.offset(-0.5F, -5.8561F, 6.1915F));
    antlers.addOrReplaceChild(
      "antler_beams",
      CubeListBuilder.create()
        .texOffs(58, 61).addBox(0.1F, -1.8217F, -0.8293F, 0.9F, 3.0F, 1.0F)
        .texOffs(54, 61).addBox(4.0F, -1.8217F, -0.8293F, 0.9F, 3.0F, 1.0F),
      PartPose.offsetAndRotation(-2.0F, 3.1184F, -7.4347F, -0.6109F, 0.0F, 0.0F)
    );
    PartDefinition leftEar = head.addOrReplaceChild("left_ear", CubeListBuilder.create(), PartPose.offset(-3.5F, -2.5535F, -0.7387F));
    leftEar.addOrReplaceChild("left_ear_blade", CubeListBuilder.create().texOffs(62, 61).addBox(-1.4381F, -1.4769F, -1.7308F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-0.5F, -0.6355F, -0.261F, 0.0F, 0.0F, -1.0472F));
    PartDefinition rightEar = head.addOrReplaceChild("right_ear", CubeListBuilder.create(), PartPose.offset(3.5F, -2.5535F, -0.7387F));
    rightEar.addOrReplaceChild("right_ear_blade", CubeListBuilder.create().texOffs(0, 63).addBox(-0.3779F, -2.0635F, -1.7308F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -0.5015F, -0.261F, 0.0F, 0.0F, 1.0472F));
    PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(-0.1F, -5.1F, -0.7F));
    tail.addOrReplaceChild("tail_tuft", CubeListBuilder.create().texOffs(43, 61).addBox(-1.0F, -3.6173F, -0.9239F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-0.5F, 0.6F, -0.3F, -0.3927F, 0.0F, 0.0F));
    root.addOrReplaceChild("front_left_leg", CubeListBuilder.create().texOffs(28, 46).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(4.0F, 8.5F, -7.7F));
    root.addOrReplaceChild("front_right_leg", CubeListBuilder.create().texOffs(44, 46).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(-2.7F, 8.5F, -7.7F));
    root.addOrReplaceChild("back_left_leg", CubeListBuilder.create().texOffs(60, 46).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(4.0F, 8.5F, 1.7F));
    root.addOrReplaceChild("back_right_leg", CubeListBuilder.create().texOffs(28, 62).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offset(-2.7F, 8.5F, 1.7F));
    return LayerDefinition.create(mesh, 128, 128);
  }

  /**
   * Restricts the emissive render pass to Rudolph's nose.
   */
  public void showOnlyNose() {
    allParts().forEach(part -> part.skipDraw = true);
    root().getChild("root").getChild("body").getChild("neck").getChild("head").getChild("rudolph_nose").skipDraw = false;
  }

  @Override
  public void setupAnim(@NonNull ReindeerRenderState state) {
    super.setupAnim(state);
    if (state.restMillis >= 0) {
      rest.apply(state.restMillis, 1F);
    }
    ReindeerAnimations.pose(root().getChild("root"), state);
  }
}
