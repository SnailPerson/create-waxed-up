package dev.mrmulle.waxedup.registry;

import dev.mrmulle.waxedup.WaxedUp;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WaxedUpSounds {
    // variable range event lets minecraft handle normal sound falloff
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, WaxedUp.MOD_ID);
    public static final RegistryObject<SoundEvent> SPRAY_USE = SOUNDS.register("spray_use",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(WaxedUp.MOD_ID, "spray_use")));

    private WaxedUpSounds() {
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
