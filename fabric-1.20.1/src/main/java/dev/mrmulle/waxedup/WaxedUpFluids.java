package dev.mrmulle.waxedup;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WaxedUpFluids {
    // fabric does droplets so 250mb = a quarter bucket
    public static final long BOTTLE_AMOUNT = FluidConstants.BUCKET / 4;
    public static final Fluid COATING = new Mixture();
    public static final Fluid OXIDISER = new Mixture();

    private WaxedUpFluids() {
    }

    static void register() {
        Registry.register(BuiltInRegistries.FLUID, WaxedUp.id("copper_coating_mixture"), COATING);
        Registry.register(BuiltInRegistries.FLUID, WaxedUp.id("oxidiser_mixture"), OXIDISER);

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            ItemStack held = player.getItemInHand(hand);
            if (player.isSpectator() || !held.is(Items.GLASS_BOTTLE)) {
                return InteractionResult.PASS;
            }
            var tank = FluidStorage.SIDED.find(level, hit.getBlockPos(), hit.getDirection());
            if (tank == null) {
                return InteractionResult.PASS;
            }
            for (Fluid fluid : new Fluid[]{COATING, OXIDISER}) {
                try (Transaction transaction = Transaction.openOuter()) {
                    if (tank.extract(FluidVariant.of(fluid), BOTTLE_AMOUNT, transaction) != BOTTLE_AMOUNT) {
                        continue;
                    }
                    if (!level.isClientSide) {
                        transaction.commit();
                        Item item = fluid == COATING ? WaxedUp.copperCoating : WaxedUp.oxidiser;
                        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(item)));
                        player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
                        level.playSound(null, hit.getBlockPos(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, 1);
                    }
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
            return InteractionResult.PASS;
        });
    }

    // just for storage there isnt a block or bucket for this stuff
    private static final class Mixture extends Fluid {
        @Override public Item getBucket() { return Items.AIR; }
        @Override public boolean isSource(FluidState state) { return true; }
        @Override public int getAmount(FluidState state) { return 8; }
        @Override public int getTickDelay(LevelReader level) { return 5; }
        @Override public float getHeight(FluidState state, BlockGetter level, BlockPos pos) { return 0; }
        @Override public float getOwnHeight(FluidState state) { return 0; }
        @Override public VoxelShape getShape(FluidState state, BlockGetter level, BlockPos pos) { return Shapes.empty(); }
        @Override protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos,
                Fluid fluid, Direction direction) { return false; }
        @Override protected Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState state) { return Vec3.ZERO; }
        @Override protected float getExplosionResistance() { return 100; }
        @Override protected BlockState createLegacyBlock(FluidState state) { return Blocks.AIR.defaultBlockState(); }
    }
}
