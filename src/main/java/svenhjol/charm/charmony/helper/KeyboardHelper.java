package svenhjol.charm.charmony.helper;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;


@SuppressWarnings("unused")
public final class KeyboardHelper {
    public static boolean isHoldingShift() {
        return InputConstants.isKeyDown(InputConstants.KEY_LSHIFT)
            || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
    }
}
