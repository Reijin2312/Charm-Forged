package svenhjol.charm.charmony.common.villages;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.TradeSets;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;

public final class TradeListings {
    private static final Map<ResourceKey<VillagerProfession>, Int2ObjectOpenHashMap<List<Supplier<ItemListing>>>> VILLAGER = new HashMap<>();
    private static final List<Supplier<ItemListing>> COMMON = new ArrayList<>();
    private static final List<Supplier<ItemListing>> RARE = new ArrayList<>();

    private TradeListings() {}

    @FunctionalInterface
    public interface ItemListing {
        @Nullable MerchantOffer getOffer(ServerLevel level, Entity merchant, RandomSource random);
    }

    public static void register(ResourceKey<VillagerProfession> profession, int tier, Supplier<ItemListing> trade) {
        VILLAGER.computeIfAbsent(profession, key -> new Int2ObjectOpenHashMap<>())
            .computeIfAbsent(tier, key -> new ArrayList<>()).add(trade);
    }

    public static void registerWanderingTrade(Supplier<ItemListing> trade, boolean isRare) {
        (isRare ? RARE : COMMON).add(trade);
    }

    public static HolderSet<VillagerTrade> extend(HolderSet<VillagerTrade> vanilla, AbstractVillager merchant,
                                                  ResourceKey<TradeSet> set) {
        List<Supplier<ItemListing>> extra = List.of();
        if (merchant instanceof Villager villager) {
            extra = forVillager(villager);
        } else if (merchant instanceof WanderingTrader) {
            if (set.equals(TradeSets.WANDERING_TRADER_COMMON)) extra = COMMON;
            if (set.equals(TradeSets.WANDERING_TRADER_UNCOMMON)) extra = RARE;
        }
        if (extra.isEmpty()) return vanilla;
        var offers = new ArrayList<>(vanilla.stream().toList());
        extra.forEach(supplier -> offers.add(Holder.direct(new RuntimeTrade(supplier.get()))));
        return HolderSet.direct(offers);
    }

    public static void addProfessionOffers(ServerLevel level, Villager villager) {
        var data = villager.getVillagerData();
        if (data.profession().value().getTrades(data.level()) != null) return;
        var remaining = new ArrayList<>(forVillager(villager));
        int added = 0;
        while (added < 2 && !remaining.isEmpty()) {
            var listing = remaining.remove(villager.getRandom().nextInt(remaining.size())).get();
            var offer = listing.getOffer(level, villager, villager.getRandom());
            if (offer != null) {
                villager.getOffers().add(offer);
                added++;
            }
        }
    }

    private static List<Supplier<ItemListing>> forVillager(Villager villager) {
        var data = villager.getVillagerData();
        var tiers = VILLAGER.get(data.profession().getKey());
        return tiers == null ? List.of() : tiers.getOrDefault(data.level(), List.of());
    }

    // These callbacks construct complete offers at roll time and are never saved as registry entries.
    private static final class RuntimeTrade extends VillagerTrade {
        private final ItemListing listing;

        private RuntimeTrade(ItemListing listing) {
            super(new TradeCost(Items.EMERALD, 1), Optional.empty(), new ItemStackTemplate(Items.EMERALD),
                Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(1)),
                Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(0)),
                Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.ConstantValue(0)),
                Optional.empty(), Optional.empty(), Optional.empty());
            this.listing = listing;
        }

        @Override
        public MerchantOffer getOffer(LootContext context) {
            return listing.getOffer(context.getLevel(), context.getOptional(LootContextParams.THIS_ENTITY), context.getRandom());
        }
    }
}
