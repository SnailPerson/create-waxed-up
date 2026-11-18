package dev.mrmulle.waxedup.fluid;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;

import java.util.function.Consumer;

public final class TintedFluidType extends FluidType {
    // borrowing water textures keeps this tiny, color does the rest
    private static final ResourceLocation STILL_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/water_still");
    private static final ResourceLocation FLOWING_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/water_flow");

    private final int tintColor;

    public TintedFluidType(int tintColor) {
        super(Properties.create()
                .density(1100)
                .viscosity(1400)
                .temperature(315));
        this.tintColor = tintColor;
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        // client only visual bits nothing gameplay related here
        consumer.accept(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }

            @Override
            public int getTintColor() {
                return tintColor;
            }
        });
    }
}
