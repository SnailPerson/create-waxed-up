package dev.mrmulle.waxedup;

import dev.mrmulle.waxedup.integration.create.CreateDeployerIntegration;
import dev.mrmulle.waxedup.integration.create.CreateSpoutIntegration;
import dev.mrmulle.waxedup.registry.WaxedUpFluids;
import dev.mrmulle.waxedup.registry.WaxedUpItems;
import dev.mrmulle.waxedup.registry.WaxedUpSounds;
import dev.mrmulle.waxedup.recipe.ConfigEnabledCondition;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(WaxedUp.MOD_ID)
public final class WaxedUp {
    public static final String MOD_ID = "waxedup";

    public WaxedUp(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        // get all the normal mod stuff wired up here
        context.registerConfig(ModConfig.Type.COMMON, WaxedUpConfig.SPEC, "waxedup-common.toml");
        CraftingHelper.register(ConfigEnabledCondition.SERIALIZER);
        WaxedUpItems.register(modBus);
        WaxedUpFluids.register(modBus);
        WaxedUpSounds.register(modBus);
        MinecraftForge.EVENT_BUS.register(WaxedUpEvents.class);
        // dont touch create classes unless create is actully there
        if (ModList.get().isLoaded("create")) {
            CreateDeployerIntegration.register();
            CreateSpoutIntegration.register(modBus);
        }
    }
}
