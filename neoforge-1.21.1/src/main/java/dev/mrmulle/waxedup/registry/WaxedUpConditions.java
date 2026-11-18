package dev.mrmulle.waxedup.registry;

import com.mojang.serialization.MapCodec;
import dev.mrmulle.waxedup.WaxedUp;
import dev.mrmulle.waxedup.recipe.ConfigEnabledCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class WaxedUpConditions {
    // neoforge wants custom recipe conditions registered by codec
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, WaxedUp.MOD_ID);
    public static final Supplier<MapCodec<ConfigEnabledCondition>> ALWAYS_ENABLE_CRAFTING_TABLE_RECIPES =
            CONDITIONS.register("always_enable_crafting_table_recipes", () -> ConfigEnabledCondition.CODEC);

    private WaxedUpConditions() {
    }

    public static void register(IEventBus bus) {
        CONDITIONS.register(bus);
    }
}
