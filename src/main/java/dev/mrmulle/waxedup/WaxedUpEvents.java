package dev.mrmulle.waxedup;

import dev.mrmulle.waxedup.integration.create.CreateOxidationIntegration;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.ModList;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class WaxedUpEvents {
    // one recipe batch is exactly one bottle
    private static final int BOTTLE_VOLUME = 250;

    private WaxedUpEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void treatPlacedCopper(BlockEvent.EntityPlaceEvent event) {
        // server only or itll spray twice
        if (!(event.getEntity() instanceof Player player)
                || !(event.getLevel() instanceof Level level)
                || level.isClientSide
                || !(player.getOffhandItem().getItem() instanceof CopperTreatmentItem)) {
            return;
        }

        if (event instanceof BlockEvent.EntityMultiPlaceEvent multiPlace) {
            // whole tank layer comes thru here, same pos can show up twice
            Set<BlockPos> seen = new HashSet<>();
            Map<BlockPos, Block> placedBlocks = new LinkedHashMap<>();
            for (BlockSnapshot snapshot : multiPlace.getReplacedBlockSnapshots()) {
                BlockPos pos = snapshot.getPos();
                Block placedBlock = level.getBlockState(pos).getBlock();
                if (seen.add(pos) && !snapshot.getReplacedBlock().is(placedBlock)) {
                    placedBlocks.put(pos, placedBlock);
                }
            }
            placedBlocks.forEach((pos, placedBlock) ->
                    treatBlock(level, pos, placedBlock, player, !pos.equals(event.getPos())));
        } else {
            treatBlock(level, event.getPos(), event.getPlacedBlock().getBlock(), player, false);
        }
    }

    private static void treatBlock(Level level, BlockPos pos, Block placedBlock, Player player,
                                   boolean additionalBlock) {
        // check offhand again it might be an empty bottle halfway thru
        ItemStack offhand = player.getOffhandItem();
        if (!(offhand.getItem() instanceof CopperTreatmentItem treatment)) {
            return;
        }

        // doors n stuff can already of changed when the other half updates
        BlockState state = level.getBlockState(pos);
        if (!state.is(placedBlock)) {
            return;
        }

        Optional<BlockState> treated = treatment.getTreatedState(state);
        // oxidation addon done the first one already, only do the extra ones here or itll go twice
        boolean changed = treated.isPresent()
                ? level.setBlock(pos, treated.get(), Block.UPDATE_ALL)
                : additionalBlock && ModList.get().isLoaded("createoxidized")
                        && CreateOxidationIntegration.treatAdditionalBlock(level, pos, state, treatment.getTreatment());
        if (!changed) {
            return;
        }
        treatment.playEffect(level, pos);
        treatment.consumeUse(player, InteractionHand.OFF_HAND);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void fillBottleFromTank(PlayerInteractEvent.RightClickBlock event) {
        // lets tanks and basins be bottled without create needing a special item
        ItemStack held = event.getItemStack();
        if (!held.is(Items.GLASS_BOTTLE)) {
            return;
        }

        Level level = event.getLevel();
        BlockEntity blockEntity = level.getBlockEntity(event.getPos());
        if (blockEntity == null) {
            return;
        }

        IFluidHandler handler = blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, null)
                .resolve()
                .orElse(null);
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
        // some blocks have more than one tank so look through all of em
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

    private record BottleMatch(net.minecraft.world.level.material.Fluid fluid, Item item) {
    }
}
