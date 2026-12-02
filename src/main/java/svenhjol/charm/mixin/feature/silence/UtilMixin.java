package svenhjol.charm.mixin.feature.silence;

import net.minecraft.util.Util;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import svenhjol.charm.feature.silence.Silence;

@Mixin(Util.class)
public class UtilMixin {
    @Redirect(
        method = "doFetchChoiceType",
        at = @At(
            value = "INVOKE",
            target = "Lorg/slf4j/Logger;debug(Ljava/lang/String;Ljava/lang/Object;)V",
            remap = false
        )
    )
    private static void hookDoFetchChoiceTypeError(Logger LOGGER, String message, Object entity) {
        if (Silence.downgradeDataFixerError()) {
            LOGGER.info(message, entity);
        } else {
            // Vanilla behavior.
            LOGGER.debug(message, entity);
        }
    }
}
