package svenhjol.charm.charmony.common.mixin.registry.villager_trades;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charm.charmony.common.villages.TradeListings;

@Mixin(Villager.class)
public class VillagerMixin {
    @Inject(method = "updateTrades", at = @At("TAIL"))
    private void charm$rollCustomProfessionTrades(ServerLevel level, CallbackInfo callback) {
        TradeListings.addProfessionOffers(level, (Villager)(Object)this);
    }
}
