package svenhjol.charmony.feature.colored_glints;

import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import svenhjol.charmony.annotation.Configurable;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.helper.EnumHelper;

public class ColoredGlints extends CommonFeature {
   public static final String GLINT_TAG = "charmony_glint";
   public static boolean enabled = false;
   @Configurable(
      name = "Default glint color",
      description = "Overrides the default enchantment glint color.\nMust be a valid dye color name.",
      requireRestart = false
   )
   public static String defaultGlintColor = DyeColor.PURPLE.getSerializedName();

   @Override
   public String description() {
      return "Customizable item enchantment colors.\nThis feature is a helper for other Charmony mods. If disabled then other mods that rely on it will not function properly.";
   }

   @Override
   public void runWhenEnabled() {
      enabled = true;
   }

   public static String getColoredGlint(ItemStack stack) {
      if (stack != null && stack.hasTag()) {
         CompoundTag tag = stack.getTag();
         if (tag != null && tag.contains("charmony_glint")) {
            return tag.getString("charmony_glint");
         }
      }

      return defaultGlintColor;
   }

   public static void applyColoredGlint(ItemStack stack, DyeColor color) {
      stack.getOrCreateTag().putString("charmony_glint", color.getSerializedName().toLowerCase(Locale.ROOT));
   }

   public static boolean hasColoredGlint(ItemStack stack) {
      return stack.getOrCreateTag().contains("charmony_glint");
   }

   public static DyeColor getDefaultGlintColor() {
      return EnumHelper.getValueOrDefault(() -> DyeColor.valueOf(defaultGlintColor), DyeColor.PURPLE);
   }
}
