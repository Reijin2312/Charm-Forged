package svenhjol.charm.feature.atlases.common;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.atlases.Atlases;

public final class Networking extends FeatureHolder<Atlases> {
    public Networking(Atlases feature) {
        super(feature);
    }

    public void sendMapToClient(ServerPlayer player, ItemStack map, boolean markDirty) {
        var mapId = map.get(DataComponents.MAP_ID);
        var mapData = MapItem.getSavedData(mapId, player.level());
        if (mapId == null || mapData == null) {
            return;
        }
        if (markDirty) {
            mapData.setColorsDirty(0, 0);
        }

        map.getItem().inventoryTick(map, player.level(), player, EquipmentSlot.MAINHAND);
        var packet = mapData.getUpdatePacket(mapId, player);
        if (packet != null) {
            player.connection.send(packet);
        }
    }

    // Server-to-client
    public record S2CSwappedAtlasSlot(int slot) implements CustomPacketPayload {
        public static Type<S2CSwappedAtlasSlot> TYPE = new Type<>(Charm.id("swapped_atlas_slot"));
        public static StreamCodec<FriendlyByteBuf, S2CSwappedAtlasSlot> CODEC =
            StreamCodec.of(S2CSwappedAtlasSlot::encode, S2CSwappedAtlasSlot::decode);

        public static void send(ServerPlayer player, int slot) {
            PacketDistributor.sendToPlayer(player, new S2CSwappedAtlasSlot(slot));
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private static void encode(FriendlyByteBuf buf, S2CSwappedAtlasSlot self) {
            buf.writeInt(self.slot);
        }

        private static S2CSwappedAtlasSlot decode(FriendlyByteBuf buf) {
            return new S2CSwappedAtlasSlot(buf.readInt());
        }
    }

    // Server-to-client
    public record S2CUpdateInventory(int slot) implements CustomPacketPayload {
        public static Type<S2CUpdateInventory> TYPE = new Type<>(Charm.id("update_atlas_inventory"));
        public static StreamCodec<FriendlyByteBuf, S2CUpdateInventory> CODEC =
            StreamCodec.of(S2CUpdateInventory::encode, S2CUpdateInventory::decode);

        public static void send(ServerPlayer player, int slot) {
            PacketDistributor.sendToPlayer(player, new S2CUpdateInventory(slot));
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private static void encode(FriendlyByteBuf buf, S2CUpdateInventory self) {
            if (self.slot >= 0) {
                buf.writeInt(self.slot);
            }
        }

        private static S2CUpdateInventory decode(FriendlyByteBuf buf) {
            return new S2CUpdateInventory(buf.readInt());
        }
    }

    // Client-to-server
    public record C2SSwapAtlasSlot(int slot) implements CustomPacketPayload {
        public static Type<C2SSwapAtlasSlot> TYPE = new Type<>(Charm.id("swap_atlas_slot"));
        public static StreamCodec<FriendlyByteBuf, C2SSwapAtlasSlot> CODEC =
            StreamCodec.of(C2SSwapAtlasSlot::encode, C2SSwapAtlasSlot::decode);

        public static void send(int slot) {
            ClientPacketDistributor.sendToServer(new C2SSwapAtlasSlot(slot));
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private static void encode(FriendlyByteBuf buf, C2SSwapAtlasSlot self) {
            buf.writeInt(self.slot);
        }

        private static C2SSwapAtlasSlot decode(FriendlyByteBuf buf) {
            return new C2SSwapAtlasSlot(buf.readInt());
        }
    }

    // Client-to-server
    public record C2STransferAtlas(int atlasSlot, int mapX, int mapZ, MoveMode moveMode) implements CustomPacketPayload {
        public static Type<C2STransferAtlas> TYPE = new Type<>(Charm.id("transfer_atlas"));
        public static StreamCodec<FriendlyByteBuf, C2STransferAtlas> CODEC =
            StreamCodec.of(C2STransferAtlas::encode, C2STransferAtlas::decode);

        public static void send(int atlasSlot, int mapX, int mapZ, MoveMode moveMode) {
            ClientPacketDistributor.sendToServer(new C2STransferAtlas(atlasSlot, mapX, mapZ, moveMode));
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void encode(FriendlyByteBuf buf, C2STransferAtlas self) {
            buf.writeInt(self.atlasSlot);
            buf.writeInt(self.mapX);
            buf.writeInt(self.mapZ);
            buf.writeEnum(self.moveMode);
        }

        public static C2STransferAtlas decode(FriendlyByteBuf buf) {
            return new C2STransferAtlas(
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readEnum(MoveMode.class)
            );
        }
    }
}
