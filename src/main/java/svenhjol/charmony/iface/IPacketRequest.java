package svenhjol.charmony.iface;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import svenhjol.charmony.annotation.Packet;
import svenhjol.charmony.enums.PacketDirection;

public interface IPacketRequest {
   default void encode(FriendlyByteBuf buf) {
   }

   default void decode(FriendlyByteBuf buf) {
   }

   default ResourceLocation id() {
      if (this.getClass().isAnnotationPresent(Packet.class)) {
         Packet annotation = this.getClass().getAnnotation(Packet.class);
         return new ResourceLocation(annotation.id());
      } else {
         throw new IllegalStateException("Missing ID for `" + this.getClass() + "`");
      }
   }

   default PacketDirection direction() {
      if (this.getClass().isAnnotationPresent(Packet.class)) {
         Packet annotation = this.getClass().getAnnotation(Packet.class);
         return annotation.direction();
      } else {
         throw new IllegalStateException("Missing packet direction for `" + this.getClass() + "`");
      }
   }
}
