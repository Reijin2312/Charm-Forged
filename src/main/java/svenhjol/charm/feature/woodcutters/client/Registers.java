package svenhjol.charm.feature.woodcutters.client;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.charmony.feature.RegisterHolder;
import svenhjol.charm.feature.woodcutters.WoodcuttersClient;
import svenhjol.charm.feature.woodcutting.Woodcutting;

public final class Registers extends RegisterHolder<WoodcuttersClient> {
    public Registers(WoodcuttersClient feature) {
        super(feature);
        var woodcutting = Resolve.feature(Woodcutting.class);
        var registry = feature.registry();
        var common = feature.linked();


        registry.menuScreen(common.registers.menu, () -> Screen::new);
        NeoForge.EVENT_BUS.addListener((RecipesReceivedEvent event) ->
            woodcutting.registers.setClientRecipes(event.getRecipeMap()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) ->
            woodcutting.registers.setClientRecipes(RecipeMap.EMPTY));

        // The woodcutter block should render transparent areas cut out.
        registry.blockRenderType(common.registers.block, ChunkSectionLayer.CUTOUT);
    }

    @Override
    public void onEnabled() {
        feature().registry().itemTab(
            feature().linked().registers.block.get(),
            CreativeModeTabs.FUNCTIONAL_BLOCKS,
            Items.STONECUTTER
        );
    }
}
