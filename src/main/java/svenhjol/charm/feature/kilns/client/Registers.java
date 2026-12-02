package svenhjol.charm.feature.kilns.client;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.charmony.feature.RegisterHolder;
import svenhjol.charm.feature.firing.Firing;
import svenhjol.charm.feature.kilns.KilnsClient;

public final class Registers extends RegisterHolder<KilnsClient> {
    public Registers(KilnsClient feature) {
        super(feature);
        var registry = feature().registry();
        var common = feature().linked();
        registry.menuScreen(common.registers.menu, () -> Screen::new);
        registry.recipeBookSearchCategory(Screen.SEARCH, Resolve.feature(Firing.class).registers.recipeBookCategory);

    }

    @Override
    public void onEnabled() {
        feature().registry().itemTab(
            feature().linked().registers.blockItem.get(),
            CreativeModeTabs.FUNCTIONAL_BLOCKS,
            Items.SMOKER
        );
    }
}
