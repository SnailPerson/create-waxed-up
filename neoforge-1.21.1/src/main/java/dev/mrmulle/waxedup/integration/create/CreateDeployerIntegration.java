package dev.mrmulle.waxedup.integration.create;

import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipeParams;
import dev.mrmulle.waxedup.WaxedUp;
import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class CreateDeployerIntegration {
    // high enough to beat normal deploying recipies
    private static final int RECIPE_PRIORITY = 100;

    private CreateDeployerIntegration() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CreateDeployerIntegration::addSprayRecipe);
    }

    private static void addSprayRecipe(DeployerRecipeSearchEvent event) {
        // processed item first, tool sitting in deployer second
        ItemStack processed = event.getInventory().getItem(0);
        ItemStack held = event.getInventory().getItem(1);
        if (!(held.getItem() instanceof CopperTreatmentItem spray)) {
            return;
        }

        event.addRecipe(() -> buildRecipe(event.getBlockEntity(), spray, processed, held), RECIPE_PRIORITY);
    }

    private static Optional<RecipeHolder<DeployerApplicationRecipe>> buildRecipe(DeployerBlockEntity deployer,
                                                                                 CopperTreatmentItem spray,
                                                                                 ItemStack processed,
                                                                                 ItemStack held) {
        // dynamic recipe means addon copper works without hardcoding every block
        Optional<ItemStack> output = spray.getTreatedItem(processed);
        if (output.isEmpty()) {
            return Optional.empty();
        }

        ResourceLocation inputId = BuiltInRegistries.ITEM.getKey(processed.getItem());
        String treatment = spray.getTreatment().name().toLowerCase(Locale.ROOT);
        ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(WaxedUp.MOD_ID,
                "deployer/" + treatment + "/" + inputId.getNamespace() + "/" + inputId.getPath());
        BlockPos effectPos = getEffectPos(deployer);
        Level level = deployer.getLevel();

        DeployerApplicationRecipe recipe = new ItemApplicationRecipe.Builder<DeployerApplicationRecipe>(
                params -> new SprayDeployingRecipe(params, level, effectPos, spray), recipeId)
                .require(Ingredient.of(processed.getItem()))
                .require(Ingredient.of(held.getItem()))
                .output(output.get())
                .build();
        return Optional.of(new RecipeHolder<>(recipeId, recipe));
    }

    private static BlockPos getEffectPos(DeployerBlockEntity deployer) {
        // just used for particles and sound location
        BlockState state = deployer.getBlockState();
        Direction facing = state.hasProperty(BlockStateProperties.FACING)
                ? state.getValue(BlockStateProperties.FACING)
                : Direction.DOWN;
        return deployer.getBlockPos().relative(facing, 2);
    }

    private static final class SprayDeployingRecipe extends DeployerApplicationRecipe {
        private final Level level;
        private final BlockPos effectPos;
        private final CopperTreatmentItem spray;

        private SprayDeployingRecipe(ItemApplicationRecipeParams params, Level level,
                                     BlockPos effectPos, CopperTreatmentItem spray) {
            super(params);
            this.level = level;
            this.effectPos = effectPos;
            this.spray = spray;
        }

        @Override
        public List<ItemStack> rollResults(RandomSource random) {
            // only play this when processing finishes not every recipe lookup
            if (level != null && !level.isClientSide) {
                spray.playEffect(level, effectPos);
            }
            return super.rollResults(random);
        }
    }
}
