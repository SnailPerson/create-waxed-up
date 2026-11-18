package dev.mrmulle.waxedup;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class WaxedUpConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ALWAYS_ENABLE_CRAFTING_TABLE_RECIPES;
    public static final ModConfigSpec.IntValue WAX_MAX_USE;
    public static final ModConfigSpec.IntValue OXI_MAX_USE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        // recipe switch is seperate since it may need a datapack reload
        builder.push("recipes");
        ALWAYS_ENABLE_CRAFTING_TABLE_RECIPES = builder
                .comment("Enable the shapeless crafting-table recipes even when Create is installed.",
                        "When false, those recipes are enabled only if Create is absent. Reload recipes after changing this value.")
                .define("alwaysEnableCraftingTableRecipes", false);
        builder.pop();

        // durability is read live from this config instead of hard coded
        builder.push("items");
        WAX_MAX_USE = builder
                .comment("Maximum uses of a Copper Coating bottle.")
                .defineInRange("waxMaxUse", 128, 1, 1_000_000);
        OXI_MAX_USE = builder
                .comment("Maximum uses of an Oxidiser bottle.")
                .defineInRange("oxiMaxUse", 128, 1, 1_000_000);
        builder.pop();

        SPEC = builder.build();
    }

    private WaxedUpConfig() {
    }
}
