package dev.mrmulle.waxedup.integration.create;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeSerializer;
import dev.mrmulle.waxedup.WaxedUp;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CreateSpoutIntegration {
    // this serializer still uses creates filling recipe type underneath
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, WaxedUp.MOD_ID);
    public static final RegistryObject<RecipeSerializer<CopperTreatmentFillingRecipe>> COPPER_TREATMENT_FILLING =
            SERIALIZERS.register("copper_treatment_filling",
                    () -> new ProcessingRecipeSerializer<>(CopperTreatmentFillingRecipe::new));

    private CreateSpoutIntegration() {
    }

    public static void register(IEventBus modBus) {
        // only called if create is loaded so this cant break standalone installs
        SERIALIZERS.register(modBus);
    }
}
