package dev.mrmulle.waxedup;

import net.minecraftforge.common.ForgeConfigSpec;

public final class WaxedUpConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ALWAYS_ENABLE_CRAFTING_TABLE_RECIPES;
    public static final ForgeConfigSpec.IntValue WAX_MAX_USE;
    public static final ForgeConfigSpec.IntValue OXI_MAX_USE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        // recipe switch is seperate since it may need a datapack reload
        builder.push("recipes");
        ALWAYS_ENABLE_CRAFTING_TABLE_RECIPES = builder
                .comment("Enable the shapeless crafting-table recipes even when Create is installed.",
                        "When false, those recipes are enabled only if Create is absent. Reload recipes after changing this value.")
                .define("alwaysEnableCraftingTableRecipes", false);
        builder.pop();

        // these are read by the item for max damage, defaults still 128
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
