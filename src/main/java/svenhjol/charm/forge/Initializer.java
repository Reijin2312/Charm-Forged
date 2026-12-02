package svenhjol.charm.forge;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import svenhjol.charm.Charm;
import svenhjol.charmony.Charmony;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.common.CommonEvents;
import svenhjol.charmony.common.CommonMod;
import svenhjol.charmony.forge.CharmBiomeModifier;

@Mod(Charm.ID)
public final class Initializer {
    public Initializer() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener((RegisterEvent event) -> event.register(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,
            new ResourceLocation("charmony", "feature_registration"), () -> CharmBiomeModifier.CODEC));
        var library = (CommonMod) Mods.common("charmony", Charmony::new);
        library.loader().init(library.features());
        var charm = (CommonMod) Mods.common(Charm.ID, Charm::new);
        charm.loader().init(charm.features());

        CommonEvents.register(MinecraftForge.EVENT_BUS);
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            library.registry().finishRegistration();
            charm.registry().finishRegistration();
            library.loader().run();
            charm.loader().run();
        }));
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ClientInitializer::new);
    }
}
