package svenhjol.charmony_api.iface;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;

public interface IVariantWoodMaterial extends IVariantMaterial {
   @Override
   default NoteBlockInstrument noteBlockInstrument() {
      return NoteBlockInstrument.BASS;
   }

   BlockSetType getBlockSetType();

   WoodType getWoodType();
}
