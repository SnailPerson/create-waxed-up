package dev.mrmulle.waxedup;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.resources.ResourceLocation;

public final class WaxedUpClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var still = new ResourceLocation("minecraft", "block/water_still");
        var flow = new ResourceLocation("minecraft", "block/water_flow");
        FluidRenderHandlerRegistry.INSTANCE.register(WaxedUpFluids.COATING, new SimpleFluidRenderHandler(still, flow, 0xFFD68135));
        FluidRenderHandlerRegistry.INSTANCE.register(WaxedUpFluids.OXIDISER, new SimpleFluidRenderHandler(still, flow, 0xFF268B78));
    }
}
