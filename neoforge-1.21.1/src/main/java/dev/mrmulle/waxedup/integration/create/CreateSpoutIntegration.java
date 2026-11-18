package dev.mrmulle.waxedup.integration.create;

import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import dev.mrmulle.waxedup.WaxedUp;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CreateSpoutIntegration {
    // register our dynamic recipe but keep it in creates normal filling list
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, WaxedUp.MOD_ID);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CopperTreatmentFillingRecipe>>
            COPPER_TREATMENT_FILLING = SERIALIZERS.register("copper_treatment_filling",
            () -> new StandardProcessingRecipe.Serializer<>(CopperTreatmentFillingRecipe::new));

    private CreateSpoutIntegration() {
    }

    public static void register(IEventBus modBus) {
        // no create means this whole class stays untouched
        SERIALIZERS.register(modBus);
    }
}
