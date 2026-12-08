package dev.mrmulle.waxedup.item;

import dev.mrmulle.waxedup.WaxedUp;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;
import java.util.Optional;

public final class CopperTreatmentItem extends Item {
    private final Treatment treatment;

    public CopperTreatmentItem(Treatment treatment, Properties properties) {
        super(properties);
        this.treatment = treatment;
    }

    public Optional<BlockState> getTreatedState(BlockState state) {
        // fabric api puts addons in these maps too so dont keep another list
        return switch (treatment) {
            case WAX -> HoneycombItem.getWaxed(state);
            case OXIDISE -> WeatheringCopper.getNext(state.getBlock()).map(block -> block.withPropertiesOf(state));
        };
    }

    public Optional<ItemStack> getTreatedItem(ItemStack input) {
        if (!(input.getItem() instanceof BlockItem blockItem)) {
            return Optional.empty();
        }
        return getTreatedState(blockItem.getBlock().defaultBlockState())
                .map(state -> state.getBlock().asItem())
                .filter(item -> item != Items.AIR && item != input.getItem())
                .map(ItemStack::new);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        var result = getTreatedState(level.getBlockState(pos));
        if (result.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && !apply(level, pos, result.get(), context.getPlayer(), context.getHand())) {
            return InteractionResult.FAIL;
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public boolean apply(Level level, BlockPos pos, BlockState result, Player player, InteractionHand hand) {
        if (!level.setBlockAndUpdate(pos, result)) {
            return false;
        }
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, result));
        playEffect(level, pos);
        if (player != null && !player.getAbilities().instabuild) {
            ItemStack stack = player.getItemInHand(hand);
            stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(hand));
            if (stack.isEmpty()) {
                player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
            }
        }
        return true;
    }

    public void playEffect(Level level, BlockPos pos) {
        if (treatment == Treatment.WAX) {
            level.levelEvent(null, 3003, pos, 0);
        }
        float pitch = 1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F;
        level.playSound(null, pos, WaxedUp.SPRAY_SOUND, SoundSource.BLOCKS, 1.0F, pitch);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        String key = treatment == Treatment.WAX ? "tooltip.waxedup.copper_coating" : "tooltip.waxedup.oxidiser";
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }

    public enum Treatment {
        WAX, OXIDISE
    }
}
