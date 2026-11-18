package dev.mrmulle.waxedup;

import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import dev.mrmulle.waxedup.registry.WaxedUpFluids;
import dev.mrmulle.waxedup.registry.WaxedUpItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.Optional;

public final class WaxedUpEvents {
    // one recipe batch is exactly one bottle
    private static final int BOTTLE_VOLUME = 250;

    private WaxedUpEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void treatPlacedCopper(BlockEvent.EntityPlaceEvent event) {
        // offhand auto spray stays serverside so it doesnt get ran twice
        if (!(event.getEntity() instanceof Player player)
                || !(event.getLevel() instanceof Level level)
                || level.isClientSide) {
            return;
        }

        ItemStack offhand = player.getOffhandItem();
        if (!(offhand.getItem() instanceof CopperTreatmentItem treatment)) {
            return;
        }

        Optional<BlockState> treated = treatment.getTreatedState(event.getPlacedBlock());
        if (treated.isEmpty()) {
            return;
        }

        BlockPos pos = event.getPos();
        // replace the state right after placement then eat one use
        level.setBlock(pos, treated.get(), Block.UPDATE_ALL);
        treatment.playEffect(level, pos);
        treatment.consumeUse(player, InteractionHand.OFF_HAND);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void fillBottleFromTank(PlayerInteractEvent.RightClickBlock event) {
        // neoforge cap lookup for basins tanks and whatever other fluid block
        ItemStack held = event.getItemStack();
        if (!held.is(Items.GLASS_BOTTLE)) {
            return;
        }

        Level level = event.getLevel();
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, event.getPos(), null);
        if (handler == null) {
            return;
        }

        BottleMatch match = findBottleMatch(handler);
        if (match == null) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level.isClientSide) {
            return;
        }

        FluidStack drained = handler.drain(new FluidStack(match.fluid(), BOTTLE_VOLUME), IFluidHandler.FluidAction.EXECUTE);
        if (drained.getAmount() != BOTTLE_VOLUME) {
            return;
        }

        Player player = event.getEntity();
        InteractionHand hand = event.getHand();
        ItemStack filledBottle = ItemUtils.createFilledResult(held, player, new ItemStack(match.item()));
        player.setItemInHand(hand, filledBottle);
        player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
        level.playSound(null, event.getPos(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private static BottleMatch findBottleMatch(IFluidHandler handler) {
        // dont assume the coating is always in tank slot zero
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            FluidStack contents = handler.getFluidInTank(tank);
            if (contents.getAmount() < BOTTLE_VOLUME) {
                continue;
            }

            if (contents.getFluid() == WaxedUpFluids.COPPER_COATING.get()) {
                return new BottleMatch(WaxedUpFluids.COPPER_COATING.get(), WaxedUpItems.COPPER_COATING.get());
            }
            if (contents.getFluid() == WaxedUpFluids.OXIDISER.get()) {
                return new BottleMatch(WaxedUpFluids.OXIDISER.get(), WaxedUpItems.OXIDISER.get());
            }
        }
        return null;
    }

    private record BottleMatch(Fluid fluid, Item item) {
    }
}
