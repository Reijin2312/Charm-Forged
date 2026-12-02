package svenhjol.charmony.helper;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument.Type;
import svenhjol.charmony.base.Mods;

public class EnumHelper {
   public static void setNoteBlockSound(String noteBlockName, Holder<SoundEvent> soundEvent, Type type) {
      try {
         NoteBlockInstrument noteBlock = NoteBlockInstrument.valueOf(noteBlockName.toUpperCase(Locale.ROOT));
         noteBlock.soundEvent = soundEvent;
         noteBlock.type = type;
      } catch (Exception var4) {
         Mods.common("charmony")
            .log()
            .error("Failed to add sound " + soundEvent + " to the noteblock " + noteBlockName + ". Maybe enum mixin was not applied?");
      }
   }

   public static void setBoatTypePlanks(String boatTypeName, Block planks) {
      try {
         net.minecraft.world.entity.vehicle.Boat.Type boatType = net.minecraft.world.entity.vehicle.Boat.Type.valueOf(boatTypeName.toUpperCase(Locale.ROOT));
         boatType.planks = planks;
      } catch (Exception var3) {
         Mods.common("charmony").log().error("Failed to add planks " + planks + " to the boat type " + boatTypeName + ". Maybe enum mixin was not applied?");
      }
   }

   public static <T> T getValueOrDefault(Supplier<T> valueOf, T defaultValue) {
      try {
         return valueOf.get();
      } catch (Exception var3) {
         return defaultValue;
      }
   }
}
