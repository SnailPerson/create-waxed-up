package dev.mrmulle.waxedup.registry;

import dev.mrmulle.waxedup.WaxedUp;
import dev.mrmulle.waxedup.item.CopperTreatmentItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WaxedUpItems {
    // deferred registers keep forge happy during mod loading
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, WaxedUp.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WaxedUp.MOD_ID);

    // base durability is needed for the bar, getMaxDamage reads the real config value
    public static final RegistryObject<CopperTreatmentItem> COPPER_COATING = ITEMS.register("copper_coating",
            () -> new CopperTreatmentItem(CopperTreatmentItem.Treatment.WAX, new Item.Properties().durability(128)));
    public static final RegistryObject<CopperTreatmentItem> OXIDISER = ITEMS.register("oxidiser",
            () -> new CopperTreatmentItem(CopperTreatmentItem.Treatment.OXIDISE, new Item.Properties().durability(128)));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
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
