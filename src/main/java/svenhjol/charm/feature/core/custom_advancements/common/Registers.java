package svenhjol.charm.feature.core.custom_advancements.common;

import svenhjol.charm.feature.core.custom_advancements.CustomAdvancements;
import svenhjol.charm.charmony.feature.RegisterHolder;

public final class Registers extends RegisterHolder<CustomAdvancements> {
    public final ActionPerformed actionPerformed;

    public Registers(CustomAdvancements feature) {
        super(feature);

        actionPerformed = new ActionPerformed();
        feature.registry().criterionTrigger("minecraft:charmony_action_performed", actionPerformed);
    }
}
