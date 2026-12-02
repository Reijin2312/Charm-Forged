package svenhjol.charmony_api.iface;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public interface IVariantMaterial extends StringRepresentable {
   default boolean isFlammable() {
      return true;
   }

   default MapColor mapColor() {
      return MapColor.COLOR_GRAY;
   }

   default int fuelTime() {
      return this.isFlammable() ? 300 : 0;
   }

   default int igniteChance() {
      return this.isFlammable() ? 30 : 0;
   }

   default int burnChance() {
      return this.isFlammable() ? 20 : 0;
   }

   default NoteBlockInstrument noteBlockInstrument() {
      return NoteBlockInstrument.HARP;
   }

   SoundType soundType();

   default Properties blockProperties() {
      return Properties.of().sound(this.soundType()).instrument(this.noteBlockInstrument()).mapColor(this.mapColor());
   }
}
