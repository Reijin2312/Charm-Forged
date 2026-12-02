package svenhjol.charmony.mixin.loot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charmony_api.event.LootTableModifyEvent;

import java.util.Map;

@Mixin(LootDataManager.class)
public class LootDataManagerMixin {
    @Inject(method = "apply", at = @At("TAIL"))
    private void charm$addLootPools(Map<LootDataType<?>, Map<ResourceLocation, ?>> resources, CallbackInfo callback) {
        var manager = (LootDataManager)(Object)this;
        for (var id : manager.getKeys(LootDataType.TABLE)) {
            var table = manager.getElement(new LootDataId<>(LootDataType.TABLE, id));
            if (table != null) {
                var pools = ((LootTableAccessor)(Object)table).charm$getPools();
                LootTableModifyEvent.INSTANCE.invoke(manager, id, builder -> {
                    var pool = builder.build();
                    pool.freeze();
                    pools.add(pool);
                });
            }
        }
    }
}
