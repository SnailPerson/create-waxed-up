package dev.mrmulle.waxedup.integration.create;

import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import dev.mrmulle.waxedup.registry.WaxedUpFluids;
import dev.mrmulle.waxedup.registry.WaxedUpItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Optional;

public final class CopperTreatmentFillingRecipe extends FillingRecipe {
    // recipe lookup and the real fill happen apart, hold onto what was checked
    private final ThreadLocal<ItemStack> matchedInput = new ThreadLocal<>();

    public CopperTreatmentFillingRecipe(ProcessingRecipeParams params) {
        super(params);
    }

    @Override
    public boolean matches(SingleRecipeInput inventory, Level level) {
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
    public List<ItemStack> rollResults(RandomSource random) {
        ItemStack input = matchedInput.get();
        matchedInput.remove();
        if (input == null) {
            return List.of();
        }
        // dont hardcode blocks here, addons can join the normal copper maps
        return getTreatment().flatMap(spray -> spray.getTreatedItem(input))
                .map(List::of)
                .orElseGet(List::of);
    }

    private Optional<CopperTreatmentItem> getTreatment() {
        int amount = getRequiredFluid().amount();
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
