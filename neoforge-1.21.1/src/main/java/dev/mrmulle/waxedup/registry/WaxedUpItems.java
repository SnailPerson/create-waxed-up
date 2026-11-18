package dev.mrmulle.waxedup.registry;

import dev.mrmulle.waxedup.WaxedUp;
import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WaxedUpItems {
    // all the item ids stay old so worlds dont break after the name change
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, WaxedUp.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WaxedUp.MOD_ID);

    // 128 here makes the durability bar exist, config can replace the max later
    public static final DeferredHolder<Item, CopperTreatmentItem> COPPER_COATING = ITEMS.register("copper_coating",
            () -> new CopperTreatmentItem(CopperTreatmentItem.Treatment.WAX, new Item.Properties().durability(128)));
    public static final DeferredHolder<Item, CopperTreatmentItem> OXIDISER = ITEMS.register("oxidiser",
            () -> new CopperTreatmentItem(CopperTreatmentItem.Treatment.OXIDISE, new Item.Properties().durability(128)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.waxedup"))
            .icon(() -> new ItemStack(COPPER_COATING.get()))
            .displayItems((parameters, output) -> {
                output.accept(COPPER_COATING.get());
                output.accept(OXIDISER.get());
            })
            .build());

    private WaxedUpItems() {
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
