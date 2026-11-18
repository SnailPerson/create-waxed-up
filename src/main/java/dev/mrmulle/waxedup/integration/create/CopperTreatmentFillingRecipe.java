package dev.mrmulle.waxedup.integration.create;

import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import dev.mrmulle.waxedup.registry.WaxedUpFluids;
import dev.mrmulle.waxedup.registry.WaxedUpItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.List;
import java.util.Optional;

public final class CopperTreatmentFillingRecipe extends FillingRecipe {
    // spout checks the recipe twice, remember the exact item from the last check
    private final ThreadLocal<ItemStack> matchedInput = new ThreadLocal<>();

    public CopperTreatmentFillingRecipe(ProcessingRecipeBuilder.ProcessingRecipeParams params) {
        super(params);
    }

    @Override
    public boolean matches(RecipeWrapper inventory, Level level) {
        ItemStack input = inventory.getItem(0);
        boolean matches = getTreatment().flatMap(spray -> spray.getTreatedItem(input)).isPresent();
        if (matches) {
            matchedInput.set(input.copyWithCount(1));
        } else {
            matchedInput.remove();
        }
        return matches;
    }

    @Override
    public List<ItemStack> rollResults() {
        ItemStack input = matchedInput.get();
        matchedInput.remove();
        if (input == null) {
            return List.of();
        }
        // result comes from the same vanilla copper maps used by the sprays
        return getTreatment().flatMap(spray -> spray.getTreatedItem(input))
                .map(List::of)
                .orElseGet(List::of);
    }

    private Optional<CopperTreatmentItem> getTreatment() {
        int amount = getRequiredFluid().getRequiredAmount();
        if (getRequiredFluid().test(new FluidStack(WaxedUpFluids.COPPER_COATING.get(), amount))) {
            return Optional.of(WaxedUpItems.COPPER_COATING.get());
        }
        if (getRequiredFluid().test(new FluidStack(WaxedUpFluids.OXIDISER.get(), amount))) {
            return Optional.of(WaxedUpItems.OXIDISER.get());
        }
        return Optional.empty();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CreateSpoutIntegration.COPPER_TREATMENT_FILLING.get();
    }
}
