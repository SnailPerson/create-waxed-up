package dev.mrmulle.waxedup.recipe;

import com.mojang.serialization.MapCodec;
import dev.mrmulle.waxedup.WaxedUpConfig;
import net.neoforged.neoforge.common.conditions.ICondition;

public final class ConfigEnabledCondition implements ICondition {
    // tiny condition object read from the fallback crafting json
    public static final ConfigEnabledCondition INSTANCE = new ConfigEnabledCondition();
    public static final MapCodec<ConfigEnabledCondition> CODEC = MapCodec.unit(INSTANCE);

    private ConfigEnabledCondition() {
    }

    @Override
    public boolean test(IContext context) {
        // when true table recipes stay even with create loaded
        return WaxedUpConfig.ALWAYS_ENABLE_CRAFTING_TABLE_RECIPES.get();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
