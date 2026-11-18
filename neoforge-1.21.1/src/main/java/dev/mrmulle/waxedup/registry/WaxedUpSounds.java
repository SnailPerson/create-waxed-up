package dev.mrmulle.waxedup.registry;

import dev.mrmulle.waxedup.WaxedUp;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WaxedUpSounds {
    // one sound for both sprays pitch randomness is done by the item
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, WaxedUp.MOD_ID);
    public static final DeferredHolder<SoundEvent, SoundEvent> SPRAY_USE = SOUNDS.register("spray_use",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(WaxedUp.MOD_ID, "spray_use")));

    private WaxedUpSounds() {
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
