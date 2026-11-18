package dev.mrmulle.waxedup.registry;

import dev.mrmulle.waxedup.WaxedUp;
import dev.mrmulle.waxedup.fluid.TintedFluidType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class WaxedUpFluids {
    // type is the rules/color while these fluid entries are what tanks store
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, WaxedUp.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, WaxedUp.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> COPPER_COATING_TYPE = FLUID_TYPES.register("copper_coating_mixture",
            () -> new TintedFluidType(0xFFD68135));
    public static final DeferredHolder<FluidType, FluidType> OXIDISER_TYPE = FLUID_TYPES.register("oxidiser_mixture",
            () -> new TintedFluidType(0xFF268B78));

    // still need flowing variants even if players mostly see this in a basin
    public static final DeferredHolder<Fluid, BaseFlowingFluid> COPPER_COATING = FLUIDS.register("copper_coating_mixture",
            () -> new BaseFlowingFluid.Source(copperCoatingProperties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid> FLOWING_COPPER_COATING = FLUIDS.register("flowing_copper_coating_mixture",
            () -> new BaseFlowingFluid.Flowing(copperCoatingProperties()));
    public static final BaseFlowingFluid.Properties COPPER_COATING_PROPERTIES = new BaseFlowingFluid.Properties(
            COPPER_COATING_TYPE, COPPER_COATING, FLOWING_COPPER_COATING)
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2);

    public static final DeferredHolder<Fluid, BaseFlowingFluid> OXIDISER = FLUIDS.register("oxidiser_mixture",
            () -> new BaseFlowingFluid.Source(oxidiserProperties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid> FLOWING_OXIDISER = FLUIDS.register("flowing_oxidiser_mixture",
            () -> new BaseFlowingFluid.Flowing(oxidiserProperties()));
    public static final BaseFlowingFluid.Properties OXIDISER_PROPERTIES = new BaseFlowingFluid.Properties(
            OXIDISER_TYPE, OXIDISER, FLOWING_OXIDISER)
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2);

    private WaxedUpFluids() {
    }

    private static BaseFlowingFluid.Properties copperCoatingProperties() {
        return COPPER_COATING_PROPERTIES;
    }

    private static BaseFlowingFluid.Properties oxidiserProperties() {
        return OXIDISER_PROPERTIES;
    }

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
    }
}
