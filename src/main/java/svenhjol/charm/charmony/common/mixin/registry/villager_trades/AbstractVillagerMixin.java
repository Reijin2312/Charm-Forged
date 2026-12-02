package svenhjol.charm.charmony.common.mixin.registry.villager_trades;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.common.villages.TradeListings;

@Mixin(AbstractVillager.class)
public class AbstractVillagerMixin {
    @ModifyExpressionValue(method = "addOffersFromTradeSet", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/trading/TradeSet;getTrades()Lnet/minecraft/core/HolderSet;"))
    private HolderSet<VillagerTrade> charm$extendTradePool(HolderSet<VillagerTrade> original, ServerLevel level,
                                                         MerchantOffers offers, ResourceKey<TradeSet> set) {
        return TradeListings.extend(original, (AbstractVillager)(Object)this, set);
    }
}
