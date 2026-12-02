package svenhjol.charm.charmony;

import net.minecraft.resources.Identifier;

public interface Registry {
    /**
     * Get the modId associated with this registry instance.
     */
    String id();

    /**
     * Create a resourcelocation using the mod associated with this registry instance.
     */
    Identifier id(String path);
}
