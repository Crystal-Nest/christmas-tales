package it.crystalnest.christmas_tales.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.crystalnest.christmas_tales.karma.Village;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Injects into {@link Villager} to identify the trade that earns a promotion.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {
  /**
   * Wraps the method {@link Villager#rewardTradeXp(MerchantOffer)}.<br>
   * Compares career levels before and after the completed trade.
   *
   * @param offer traded offer.
   * @param original vanilla experience award.
   */
  @WrapMethod(method = "rewardTradeXp")
  private void wrapRewardTradeXp(MerchantOffer offer, Operation<Void> original) {
    Villager villager = (Villager) (Object) this;
    int previousRank = villager.getVillagerData().level();
    original.call(offer);
    Village.trade(villager, previousRank);
  }
}
