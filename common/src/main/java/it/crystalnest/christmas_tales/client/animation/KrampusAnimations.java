package it.crystalnest.christmas_tales.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.PartNames;

/**
 * Walking and attack keyframes for Krampus.
 */
public final class KrampusAnimations {

  /**
   * Left hoof bone name.
   */
  private static final String LEFT_HOOF = "left_hoof";

  /**
   * Right hoof bone name.
   */
  private static final String RIGHT_HOOF = "right_hoof";

  /**
   * Tail base bone name.
   */
  private static final String TAIL_BASE = "tail_base";

  /**
   * Tail middle bone name.
   */
  private static final String TAIL_MIDDLE = "tail_middle";

  /**
   * Tail tip bone name.
   */
  private static final String TAIL_TIP = "tail_tip";

  /**
   * Left finger 1 tip bone name.
   */
  private static final String LEFT_FINGER_1_TIP = "left_finger_1_tip";

  /**
   * Left finger 1 bone name.
   */
  private static final String LEFT_FINGER_1 = "left_finger_1";

  /**
   * Left finger 4 tip bone name.
   */
  private static final String LEFT_FINGER_4_TIP = "left_finger_4_tip";

  /**
   * Left finger 3 tip bone name.
   */
  private static final String LEFT_FINGER_3_TIP = "left_finger_3_tip";

  /**
   * Left finger 2 tip bone name.
   */
  private static final String LEFT_FINGER_2_TIP = "left_finger_2_tip";

  /**
   * Walking cycle.
   */
  public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(2.95833F).looping()
    .addAnimation(
      LEFT_HOOF,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 55.625F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 41.25F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 69.375F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.49F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_HOOF,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(-0.6676018653F, 0.2104940591F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(-0.02F, 0.01F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "left_shin",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -42.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.625F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -39.375F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -41.46F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "left_shin",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(-0.3693379904F, 1.1061597754F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(-0.01F, 0.03F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 42.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 41.25F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 40.97F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(-0.5030886208F, -4.7799946246F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.125F, KeyframeAnimations.posVec(0.16F, -3.77F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.posVec(3.5F, -1.7F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.29167F, KeyframeAnimations.posVec(6.39F, -0.34F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(7.5F, -0.78F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.45833F, KeyframeAnimations.posVec(2.39F, -2.64F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(-0.28F, -4.62F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      RIGHT_HOOF,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.91667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 59.8611F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.45833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 63.6806F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.79167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 60.2618F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 26.05F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      RIGHT_HOOF,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(-0.9537169507F, 0.3007057995F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.55F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(-0.91F, 0.29F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_shin",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -42.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.79167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -24.8611F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.97F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_shin",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.2588190451F, 0.9659258263F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(-0.409718316F, 0.2206820588F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.24F, 0.95F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 42.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.91667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 37.9167F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.16F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(7.4428107698F, -1.5113046684F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.25F, KeyframeAnimations.posVec(6.28F, -1.21F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.posVec(5.11F, -1.06F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.posVec(3.94F, -1.11F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.125F, KeyframeAnimations.posVec(2.19F, -1.61F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.44F, -2.51F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.posVec(0.4F, -0.68F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.91667F, KeyframeAnimations.posVec(0.38F, -0.13F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.45833F, KeyframeAnimations.posVec(3.91F, 0.18F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.79167F, KeyframeAnimations.posVec(6.08F, 0.87F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(7.17F, -1.03F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(7.1566F, 2.2493F, -17.3594F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(8.5778F, 1.0053F, 1.4133F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.79167F, KeyframeAnimations.degreeVec(3.83F, -0.114F, 12.7426F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(7.04F, 2.17F, -16.32F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-2.36F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -4.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, -2.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, -4.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, -2.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, -3.89F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-4.6999F, 1.7082F, 7.4299F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(4.6999F, -1.7082F, 7.4299F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-4.44F, 1.61F, 7.99F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -5.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, -3.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, -5.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, -3.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, -4.89F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "tail",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-7.2472F, 1.936F, 14.8774F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(9.6658F, -2.576F, 14.7822F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-6.78F, 1.81F, 14.87F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "tail",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -4.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, -2.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, -4.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, -2.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, -3.89F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_BASE,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.69F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_BASE,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_MIDDLE,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.17F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_MIDDLE,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 6.39F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.2394141004F, -0.6577848345F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.posVec(-0.1043674677F, -0.2112115787F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.2394141004F, -0.6577848345F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.posVec(-0.1043674677F, -0.2112115787F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.22F, -0.64F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "root",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "root",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.29167F, KeyframeAnimations.degreeVec(-6.2263F, 0.2958F, 12.2907F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-9.4081F, -3.4049F, -19.7197F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.5F, KeyframeAnimations.degreeVec(-8.1014F, -0.5429F, 6.8329F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-0.68F, -0.05F, 18.9F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.TONGUE,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(9.9627F, -0.8672F, -15.0755F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-9.9627F, 0.8672F, -15.0755F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(9.41F, -0.82F, -15.08F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.TONGUE,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.6742775082F, -0.3906598683F, 0.0522939222F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.512500934F, -0.2270969005F, -0.0323460851F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.67F, -0.39F, 0.05F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_1_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0569F, -1.2925F, 29.9719F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.004F, -1.9624F, 5.0323F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.03F, -1.31F, 29.28F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_1_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_1,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.1062F, -0.5337F, 12.4876F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-0.2458F, -2.3086F, -29.9657F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.1F, -0.58F, 11.31F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_1,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_4_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.1158F, -0.7515F, 17.4827F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-0.9015F, -1.8543F, -12.4586F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.09F, -0.78F, 16.65F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_4_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "left_finger_4",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.1062F, -0.5337F, 12.4876F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-0.281F, -1.7656F, -17.4763F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.1F, -0.56F, 11.66F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "left_finger_4",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "left_finger_3",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.1062F, -0.5337F, 12.4876F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-0.2622F, -2.2008F, -27.4675F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.1F, -0.58F, 11.38F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "left_finger_3",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_3_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.1134F, -0.6425F, 14.9851F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-0.8022F, -1.6749F, -12.46F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.08F, -0.67F, 14.23F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_3_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "left_finger_2",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-26.4031F, -7.9812F, 1.8749F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-14.5318F, -12.4389F, -0.2405F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-26.07F, -8.1F, 1.81F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "left_finger_2",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_2_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(16.2999F, -4.0804F, -5.5385F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.45F, -0.11F, -0.15F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_2_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_2_tip",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-30.9069F, 10.589F, -2.9351F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-30.91F, 10.59F, -2.94F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_2",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(16.5038F, -5.9031F, -0.8569F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(42.1379F, 4.1464F, -1.2581F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(17.22F, -5.62F, -0.87F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_1_tip",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-2.2234F, 2.0625F, 44.8629F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-0.06F, 0.06F, 1.25F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_1",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0356F, 1.6064F, -37.4663F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.0817F, 3.2819F, 9.9438F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(0.01F, 1.66F, -36.15F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_3",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-0.2399F, 2.1979F, -52.4612F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.9322F, 4.0412F, 7.3999F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-0.29F, 2.25F, -50.8F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_3_tip",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-3.436F, 2.1934F, 52.2869F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-0.1F, 0.06F, 1.45F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_4",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0006F, 1.7097F, -39.9649F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.2488F, 3.765F, 17.4296F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-0.03F, 1.77F, -38.37F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_4_tip",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.3862F, 0.7729F, 22.4352F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.95833F, KeyframeAnimations.degreeVec(-0.04F, 0.02F, 0.62F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .build();

  /**
   * Melee attack.
   */
  public static final AnimationDefinition MELEE = AnimationDefinition.Builder.withLength(1.75F)
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.83333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -127.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -155.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.83333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -30.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -35.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.625F, KeyframeAnimations.posVec(-0.1731516912F, -0.7810368057F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.SCALE,
        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "tail",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.1646F, -7.4982F, -0.0108F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_BASE,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.58333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 40.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_MIDDLE,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.58333F, KeyframeAnimations.degreeVec(0.4978F, -0.0988F, 13.8552F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.6523F, -0.0139F, 4.9572F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.58333F, KeyframeAnimations.degreeVec(0.434F, -0.2631F, 33.8545F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.6523F, -0.0139F, 4.9572F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "root",
      new AnimationChannel(
        AnimationChannel.Targets.SCALE,
        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0F, 0.96F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.83333F, KeyframeAnimations.scaleVec(1.0F, 1.0807F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.45833F, KeyframeAnimations.scaleVec(1.0F, 0.9557F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.83333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -137.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -147.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.SCALE,
        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.TONGUE,
      new AnimationChannel(
        AnimationChannel.Targets.SCALE,
        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_4_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_2_tip",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(-9.9975F, -0.2174F, -0.0143F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_1_tip",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_3_tip",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 32.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "right_finger_4_tip",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_1,
      new AnimationChannel(
        AnimationChannel.Targets.SCALE,
        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.0F, 1.34F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_2_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(17.4958F, 0.3788F, -0.0332F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_1_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      LEFT_FINGER_3_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 27.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .build();

  /**
   * Coal throw.
   */
  public static final AnimationDefinition RANGED = AnimationDefinition.Builder.withLength(2.25F)
    .addAnimation(
      LEFT_HOOF,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.25F, KeyframeAnimations.degreeVec(-1.8589F, 0.0624F, -3.1604F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.9722F, -0.0435F, -11.8524F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.0F, KeyframeAnimations.degreeVec(-0.5308F, -0.0043F, -1.9548F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.58333F, KeyframeAnimations.posVec(2.3127169825F, -0.3108123447F, -0.0002956692F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.posVec(2.954423259F, -0.5209445331F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.25F, KeyframeAnimations.posVec(2.8921506646F, 0.4770513417F, 0.0112409041F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      RIGHT_HOOF,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.25F, KeyframeAnimations.degreeVec(-1.8589F, 0.0624F, -3.1604F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.9423F, -0.0364F, -11.3533F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.0F, KeyframeAnimations.degreeVec(-0.5207F, -0.0024F, -1.7886F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.posVec(-1.969615506F, 0.3472963554F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.25F, KeyframeAnimations.posVec(-1.9509337278F, 0.0478975929F, -0.0033722712F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -232.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -232.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.20833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -102.5F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(-4.5044F, -19.5065F, 20.7746F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(-4.5044F, -19.5065F, 20.7746F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-2.0765F, -5.4995F, -27.2243F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "tail",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -15.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.25F, KeyframeAnimations.degreeVec(5.9736F, 0.0539F, 21.9636F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      TAIL_TIP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "root",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(-90.0F, -10.0F, -90.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(73.1997F, -11.9855F, 72.7359F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "root",
      new AnimationChannel(
        AnimationChannel.Targets.SCALE,
        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.25F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.625F, KeyframeAnimations.scaleVec(1.0F, 0.96F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.0F, KeyframeAnimations.scaleVec(1.0F, 1.034F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -25.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.TONGUE,
      new AnimationChannel(
        AnimationChannel.Targets.SCALE,
        new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.25F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .build();

  private KrampusAnimations() {}
}
