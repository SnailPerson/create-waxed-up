package dev.mrmulle.waxedup.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
    @Unique
    private static final ThreadLocal<Map<BlockPos, BlockState>> WAXEDUP_PLACED = new ThreadLocal<>();

    @WrapOperation(method = "useOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/BlockItem;place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult waxedup$treatPlacement(BlockItem item, BlockPlaceContext context,
                                                      Operation<InteractionResult> place) {
        var player = context.getPlayer();
        Level level = context.getLevel();
        if (level.isClientSide || player == null || context.getHand() != InteractionHand.MAIN_HAND
                || !(player.getOffhandItem().getItem() instanceof CopperTreatmentItem)) {
            return place.call(item, context);
        }

        // wait for place to finish its whole thing, tanks call placeBlock a bunch of times
        Map<BlockPos, BlockState> previous = WAXEDUP_PLACED.get();
        Map<BlockPos, BlockState> placed = new LinkedHashMap<>();
        WAXEDUP_PLACED.set(placed);
        InteractionResult result;
        try {
            result = place.call(item, context);
        } finally {
            if (previous == null) {
                WAXEDUP_PLACED.remove();
            } else {
                WAXEDUP_PLACED.set(previous);
            }
        }
        if (!result.consumesAction()) {
            return result;
        }

        for (var entry : placed.entrySet()) {
            // bottle can run out before all the blocks got done
            if (!(player.getOffhandItem().getItem() instanceof CopperTreatmentItem spray)) {
                break;
            }
            BlockPos pos = entry.getKey();
            BlockState current = level.getBlockState(pos);
            if (current.is(entry.getValue().getBlock())) {
                spray.getTreatedState(current).ifPresent(state -> spray.apply(level, pos, state, player, InteractionHand.OFF_HAND));
            }
        }
        return result;
    }

    @Inject(method = "placeBlock", at = @At("RETURN"))
    private void waxedup$collectPlacedBlock(BlockPlaceContext context, BlockState state,
                                           CallbackInfoReturnable<Boolean> callback) {
        var placed = WAXEDUP_PLACED.get();
        if (placed != null && callback.getReturnValueZ()) {
            placed.put(context.getClickedPos().immutable(), state);
        }
    }
}
