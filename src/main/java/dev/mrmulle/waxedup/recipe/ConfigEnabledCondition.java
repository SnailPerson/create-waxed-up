package dev.mrmulle.waxedup.recipe;

import com.google.gson.JsonObject;
import dev.mrmulle.waxedup.WaxedUp;
import dev.mrmulle.waxedup.WaxedUpConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

public final class ConfigEnabledCondition implements ICondition {
    // used by the fallback recipe json when create is also installed
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(WaxedUp.MOD_ID, "always_enable_crafting_table_recipes");
    public static final Serializer SERIALIZER = new Serializer();

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        // false means the other not-loaded condition decides it
        return WaxedUpConfig.ALWAYS_ENABLE_CRAFTING_TABLE_RECIPES.get();
    }

    public static final class Serializer implements IConditionSerializer<ConfigEnabledCondition> {
        @Override
        public void write(JsonObject json, ConfigEnabledCondition value) {
        }

        @Override
        public ConfigEnabledCondition read(JsonObject json) {
            return new ConfigEnabledCondition();
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
