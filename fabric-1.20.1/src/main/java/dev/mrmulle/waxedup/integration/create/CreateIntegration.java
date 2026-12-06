package dev.mrmulle.waxedup.integration.create;

import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeSerializer;
import dev.mrmulle.waxedup.WaxedUp;
import dev.mrmulle.waxedup.WaxedUpFluids;
import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;
import java.util.Optional;

public final class CreateIntegration {
    private static final RecipeSerializer<CopperFilling> FILLING =
            new ProcessingRecipeSerializer<>(CopperFilling::new);

    private CreateIntegration() {
    }

    public static void register() {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, WaxedUp.id("copper_treatment_filling"), FILLING);
        DeployerRecipeSearchEvent.EVENT.register(CreateIntegration::addDeployerRecipe);
    }

    private static void addDeployerRecipe(DeployerRecipeSearchEvent event) {
        ItemStack input = event.getInventory().getItem(0);
        ItemStack held = event.getInventory().getItem(1);
        if (!(held.getItem() instanceof CopperTreatmentItem spray)) {
            return;
        }
        event.addRecipe(() -> spray.getTreatedItem(input).map(output -> {
            var deployer = event.getBlockEntity();
            Direction facing = deployer.getBlockState().getValue(BlockStateProperties.FACING);
            BlockPos effectPos = deployer.getBlockPos().relative(facing, 2);
            Level level = deployer.getLevel();
            return new ProcessingRecipeBuilder<DeployerApplicationRecipe>(
                    params -> new SprayDeploying(params, level, effectPos, spray),
                    WaxedUp.id("deployer/copper_treatment"))
                    .require(Ingredient.of(input.getItem()))
                    .require(Ingredient.of(held.getItem()))
                    .output(output)
                    .build();
        }), 100);
    }

    private static final class SprayDeploying extends DeployerApplicationRecipe {
        private final Level level;
        private final BlockPos effectPos;
        private final CopperTreatmentItem spray;

        private SprayDeploying(ProcessingRecipeBuilder.ProcessingRecipeParams params, Level level,
                               BlockPos effectPos, CopperTreatmentItem spray) {
            super(params);
            this.level = level;
            this.effectPos = effectPos;
            this.spray = spray;
        }

        @Override
        public List<ItemStack> rollResults(List<ProcessingOutput> outputs) {
            // dont play any sound till its actually used
            if (level != null && !level.isClientSide) {
                spray.playEffect(level, effectPos);
            }
            return super.rollResults(outputs);
        }
    }

    private static final class CopperFilling extends FillingRecipe {
        // create asks if it matches then wants a result later with no input again
        private final ThreadLocal<ItemStack> matched = new ThreadLocal<>();

        private CopperFilling(ProcessingRecipeBuilder.ProcessingRecipeParams params) {
            super(params);
        }

        @Override
        public boolean matches(Container input, Level level) {
            var fluid = getRequiredFluid();
            long amount = fluid.getRequiredAmount();
            Optional<ItemStack> result = Optional.empty();
            if (fluid.test(new FluidStack(WaxedUpFluids.COATING, amount))) {
                result = WaxedUp.copperCoating.getTreatedItem(input.getItem(0));
            } else if (fluid.test(new FluidStack(WaxedUpFluids.OXIDISER, amount))) {
                result = WaxedUp.oxidiser.getTreatedItem(input.getItem(0));
            }
            result.ifPresentOrElse(matched::set, matched::remove);
            return result.isPresent();
        }

        @Override
        public List<ItemStack> rollResults() {
            ItemStack result = matched.get();
            matched.remove();
            return result == null ? List.of() : List.of(result);
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return FILLING;
        }
    }
}
