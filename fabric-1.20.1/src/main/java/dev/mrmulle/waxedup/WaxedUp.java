package dev.mrmulle.waxedup;

import dev.mrmulle.waxedup.integration.create.CreateIntegration;
import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class WaxedUp implements ModInitializer {
    public static final String MOD_ID = "waxedup";
    public static final ResourceLocation SPRAY_SOUND_ID = id("spray_use");
    public static final SoundEvent SPRAY_SOUND = SoundEvent.createVariableRangeEvent(SPRAY_SOUND_ID);

    public static final boolean HAS_CREATE = FabricLoader.getInstance().isModLoaded("create");

    public static CopperTreatmentItem copperCoating;
    public static CopperTreatmentItem oxidiser;

    @Override
    public void onInitialize() {
        var config = WaxedUpConfig.load();
        copperCoating = registerSpray("copper_coating", CopperTreatmentItem.Treatment.WAX, config.waxMaxUse());
        oxidiser = registerSpray("oxidiser", CopperTreatmentItem.Treatment.OXIDISE, config.oxiMaxUse());
        Registry.register(BuiltInRegistries.SOUND_EVENT, SPRAY_SOUND_ID, SPRAY_SOUND);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.waxedup"))
                .icon(() -> new ItemStack(copperCoating))
                .displayItems((params, output) -> {
                    output.accept(copperCoating);
                    output.accept(oxidiser);
                }).build());

        WaxedUpFluids.register();
        ResourceConditions.register(id("crafting_enabled"), json -> !HAS_CREATE || config.alwaysEnableCraftingTableRecipes());
        // leave create classes alone if its not there
        if (HAS_CREATE) {
            CreateIntegration.register();
        }
    }

    private static CopperTreatmentItem registerSpray(String name, CopperTreatmentItem.Treatment treatment, int uses) {
        CopperTreatmentItem item = new CopperTreatmentItem(treatment, new Item.Properties().durability(uses));
        Registry.register(BuiltInRegistries.ITEM, id(name), item);
        return item;
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
