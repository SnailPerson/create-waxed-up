package dev.mrmulle.waxedup.item;

import dev.mrmulle.waxedup.WaxedUpConfig;
import dev.mrmulle.waxedup.integration.create.CreateOxidationIntegration;
import dev.mrmulle.waxedup.registry.WaxedUpSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.fml.ModList;

import java.util.List;
import java.util.Optional;

public final class CopperTreatmentItem extends Item {
    private final Treatment treatment;

    public CopperTreatmentItem(Treatment treatment, Properties properties) {
        super(properties);
        this.treatment = treatment;
    }

    public Optional<BlockState> getTreatedState(BlockState state) {
        // go through vanilla/neoforge maps so modded copper can work aswell
        return switch (treatment) {
            case WAX -> HoneycombItem.getWaxed(state);
            case OXIDISE -> WeatheringCopper.getNext(state.getBlock())
                    .map(block -> block.withPropertiesOf(state));
        };
    }

    public Optional<ItemStack> getTreatedItem(ItemStack input) {
        // belt items arent placed yet so look at the block they would place
        if (!(input.getItem() instanceof BlockItem blockItem)) {
            return Optional.empty();
        }

        BlockState state = blockItem.getBlock().defaultBlockState();
        // pipe stage is on the stack so let the addon do it if its there
        if (ModList.get().isLoaded("createoxidized")) {
            Optional<ItemStack> result = CreateOxidationIntegration.treatItem(input, state, treatment);
            if (result.isPresent()) {
                return result;
            }
        }

        return getTreatedState(state)
                .map(BlockState::getBlock)
                .map(Block::asItem)
                .filter(item -> item != Items.AIR && item != input.getItem())
                .map(ItemStack::new);
    }

    public Treatment getTreatment() {
        return treatment;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // deployers using a block and players both end up in here
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Optional<BlockState> treated = getTreatedState(level.getBlockState(pos));
        if (treated.isEmpty()) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            Player player = context.getPlayer();
            BlockState newState = treated.get();
            level.setBlock(pos, newState, Block.UPDATE_ALL);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
            playEffect(level, pos);
            if (player != null) {
                consumeUse(player, context.getHand());
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public void playEffect(Level level, BlockPos pos) {
        // vanilla wax sparkle plus the slightly random spray pitch
        if (treatment == Treatment.WAX) {
            level.levelEvent(null, 3003, pos, 0);
        }
        float pitch = 1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F;
        level.playSound(null, pos, WaxedUpSounds.SPRAY_USE.get(), SoundSource.BLOCKS, 1.0F, pitch);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return treatment == Treatment.WAX
                ? WaxedUpConfig.WAX_MAX_USE.get()
                : WaxedUpConfig.OXI_MAX_USE.get();
    }

    public void consumeUse(Player player, InteractionHand hand) {
        if (player.getAbilities().instabuild) {
            return;
        }

        ItemStack stack = player.getItemInHand(hand);
        // dont lose the actual bottle at zero durability
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        stack.hurtAndBreak(1, player, slot);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String key = treatment == Treatment.WAX
                ? "tooltip.waxedup.copper_coating"
                : "tooltip.waxedup.oxidiser";
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    public enum Treatment {
        WAX,
        OXIDISE
    }
}
