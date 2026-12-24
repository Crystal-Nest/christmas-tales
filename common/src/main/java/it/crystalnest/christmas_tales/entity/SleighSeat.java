package it.crystalnest.christmas_tales.entity;

import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Passenger order and local coordinates of the flying team, from the driver to Rudolph.
 */
public enum SleighSeat {
  /**
   * Santa's seat.
   */
  DRIVER(0, 0, 0),
  /**
   * Left reindeer in row 1 from the sleigh.
   */
  LEFT_1(0, -1, 27),
  /**
   * Right reindeer in row 1 from the sleigh.
   */
  RIGHT_1(0, 1, 29),
  /**
   * Left reindeer in row 2 from the sleigh.
   */
  LEFT_2(1, -1, 20),
  /**
   * Right reindeer in row 2 from the sleigh.
   */
  RIGHT_2(1, 1, 22),
  /**
   * Left reindeer in row 3 from the sleigh.
   */
  LEFT_3(2, -1, 13),
  /**
   * Right reindeer in row 3 from the sleigh.
   */
  RIGHT_3(2, 1, 15),
  /**
   * Left reindeer in row 4 from the sleigh.
   */
  LEFT_4(3, -1, 6),
  /**
   * Right reindeer in row 4 from the sleigh.
   */
  RIGHT_4(3, 1, 8),
  /**
   * Rudolph at the head of the formation.
   */
  LEADER(4, 0, 0);

  /**
   * Seats in the order used to mount and synchronize passengers.
   */
  public static final List<SleighSeat> ORDER = List.of(values());

  /**
   * Duration of one wave in reference animation ticks.
   */
  public static final int PERIOD = 40;

  /**
   * Distance in rows from the rear pair.
   */
  private final int row;

  /**
   * Lateral direction, or zero on the center line.
   */
  private final int side;

  /**
   * Delay behind the leader in reference animation ticks.
   */
  private final int delay;

  /**
   * @param row zero-based row from the rear.
   * @param side signed lateral direction.
   * @param delay phase delay in ticks.
   */
  SleighSeat(int row, int side, int delay) {
    this.row = row;
    this.side = side;
    this.delay = delay;
  }

  /**
   * Returns the lateral direction of this seat.
   *
   * @return negative or positive local X direction, or zero on the center line.
   */
  public int side() {
    return side;
  }

  /**
   * Converts the shared clock to the local animation time.
   *
   * @param age formation age in reference ticks.
   * @return nonnegative age in reference ticks.
   */
  public double animationAge(double age) {
    return age + (PERIOD - delay) % PERIOD;
  }

  /**
   * Returns the passenger's position relative to the sleigh before yaw rotation.
   *
   * @param age formation age in reference ticks.
   * @return local riding position in blocks.
   */
  public Vec3 position(double age) {
    if (this == DRIVER) {
      return new Vec3(0, 0.11, -0.83);
    }
    double phase = animationAge(age) * 2 * Math.PI / PERIOD;
    return new Vec3(side * 1.08, 0.16 + 0.16 * Math.sin(phase), 3.8 + row * 2.85);
  }
}
