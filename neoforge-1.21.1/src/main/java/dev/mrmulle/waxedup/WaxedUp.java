package dev.mrmulle.waxedup;

import dev.mrmulle.waxedup.integration.create.CreateDeployerIntegration;
import dev.mrmulle.waxedup.integration.create.CreateSpoutIntegration;
import dev.mrmulle.waxedup.registry.WaxedUpConditions;
import dev.mrmulle.waxedup.registry.WaxedUpFluids;
import dev.mrmulle.waxedup.registry.WaxedUpItems;
import dev.mrmulle.waxedup.registry.WaxedUpSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(WaxedUp.MOD_ID)
public final class WaxedUp {
    public static final String MOD_ID = "waxedup";

    public WaxedUp(IEventBus modBus, ModContainer modContainer) {
        // most of the setup lives here so its easy to find later
        modContainer.registerConfig(ModConfig.Type.COMMON, WaxedUpConfig.SPEC, "waxedup-common.toml");
        WaxedUpItems.register(modBus);
        WaxedUpFluids.register(modBus);
        WaxedUpSounds.register(modBus);
        WaxedUpConditions.register(modBus);
        NeoForge.EVENT_BUS.register(WaxedUpEvents.class);
        // this class directly uses create api so only load it when safe
        if (ModList.get().isLoaded("create")) {
            CreateDeployerIntegration.register();
            CreateSpoutIntegration.register(modBus);
        }
    }
}
