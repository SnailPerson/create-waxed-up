package dev.mrmulle.waxedup.integration.create;

import dev.mrmulle.createoxidized.OxidationItemData;
import dev.mrmulle.createoxidized.OxidationProperties;
import dev.mrmulle.createoxidized.OxidationStage;
import dev.mrmulle.createoxidized.WaxedUpCompat;
import dev.mrmulle.waxedup.item.CopperTreatmentItem.Treatment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public final class CreateOxidationIntegration {
    private CreateOxidationIntegration() {
    }

    public static boolean treatAdditionalBlock(Level level, BlockPos pos, BlockState state, Treatment treatment) {
        return WaxedUpCompat.treat(level, pos, state, addonTreatment(treatment));
    }

    public static Optional<ItemStack> treatItem(ItemStack input, BlockState state, Treatment treatment) {
        if (!OxidationProperties.isOxidizable(state)) {
            return Optional.empty();
        }

        // same item id for all the pipe stages, check the stack or everythings gonna look fresh
        Optional<OxidationItemData.StoredState> stored = OxidationItemData.read(input);
        if (stored.isPresent()) {
            state = state.setValue(OxidationProperties.STAGE, stored.get().stage())
                    .setValue(OxidationProperties.WAXED, stored.get().waxed());
        }
        if (!WaxedUpCompat.canTreat(state, addonTreatment(treatment))) {
            return Optional.empty();
        }

        boolean wax = treatment == Treatment.WAX;
        OxidationStage stage = state.getValue(OxidationProperties.STAGE);
        ItemStack output = input.copyWithCount(1);
        // take the old prefix off or you get weathered exposed pipe etc
        if (stored.isPresent()
                && output.getHoverName().getContents() instanceof TranslatableContents name
                && name.getKey().startsWith("item.createoxidized.variant.")
                && name.getArgs().length == 1
                && name.getArgs()[0] instanceof Component baseName) {
            output.set(DataComponents.CUSTOM_NAME, baseName);
        }
        OxidationItemData.write(output, wax ? stage : stage.next(), wax);
        return Optional.of(output);
    }

    private static WaxedUpCompat.Treatment addonTreatment(Treatment treatment) {
        return treatment == Treatment.WAX ? WaxedUpCompat.Treatment.WAX : WaxedUpCompat.Treatment.OXIDIZE;
    }
}
