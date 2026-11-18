package dev.mrmulle.waxedup.registry;

import dev.mrmulle.waxedup.WaxedUp;
import dev.mrmulle.waxedup.fluid.TintedFluidType;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WaxedUpFluids {
    // fluid types hold behavior, fluids are the actual registry objects
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, WaxedUp.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, WaxedUp.MOD_ID);

    public static final RegistryObject<FluidType> COPPER_COATING_TYPE = FLUID_TYPES.register("copper_coating_mixture",
            () -> new TintedFluidType(0xFFD68135));
    public static final RegistryObject<FluidType> OXIDISER_TYPE = FLUID_TYPES.register("oxidiser_mixture",
            () -> new TintedFluidType(0xFF268B78));

    // source and flowing both need registering even though these mostly live in tanks
    public static final RegistryObject<ForgeFlowingFluid> COPPER_COATING = FLUIDS.register("copper_coating_mixture",
            () -> new ForgeFlowingFluid.Source(copperCoatingProperties()));
    public static final RegistryObject<ForgeFlowingFluid> FLOWING_COPPER_COATING = FLUIDS.register("flowing_copper_coating_mixture",
            () -> new ForgeFlowingFluid.Flowing(copperCoatingProperties()));
    public static final ForgeFlowingFluid.Properties COPPER_COATING_PROPERTIES = new ForgeFlowingFluid.Properties(
            COPPER_COATING_TYPE, COPPER_COATING, FLOWING_COPPER_COATING)
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2);

    public static final RegistryObject<ForgeFlowingFluid> OXIDISER = FLUIDS.register("oxidiser_mixture",
            () -> new ForgeFlowingFluid.Source(oxidiserProperties()));
    public static final RegistryObject<ForgeFlowingFluid> FLOWING_OXIDISER = FLUIDS.register("flowing_oxidiser_mixture",
            () -> new ForgeFlowingFluid.Flowing(oxidiserProperties()));
    public static final ForgeFlowingFluid.Properties OXIDISER_PROPERTIES = new ForgeFlowingFluid.Properties(
            OXIDISER_TYPE, OXIDISER, FLOWING_OXIDISER)
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2);

    private WaxedUpFluids() {
    }

    private static ForgeFlowingFluid.Properties copperCoatingProperties() {
        return COPPER_COATING_PROPERTIES;
    }

    private static ForgeFlowingFluid.Properties oxidiserProperties() {
        return OXIDISER_PROPERTIES;
    }

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
    }
}
