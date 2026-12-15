package com.xslrdv.xintech.diving.registry;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.fluid.GasFluid;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
        DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, Diving.MODID);
    public static final DeferredRegister<Fluid> FLUIDS =
        DeferredRegister.create(Registries.FLUID, Diving.MODID);

    public static final DeferredHolder<FluidType, FluidType> OXYGEN_TYPE =
        FLUID_TYPES.register("oxygen", () -> new FluidType(
            FluidType.Properties.create()
                .descriptionId("fluid." + Diving.MODID + ".oxygen")
                .density(-1000)
                .viscosity(500)
                .temperature(293)
                .canConvertToSource(false)
                .canDrown(false)
                .canSwim(false)
                .supportsBoating(false)
        ));

    public static final DeferredHolder<Fluid, GasFluid> OXYGEN =
        FLUIDS.register("oxygen", () -> new GasFluid(OXYGEN_TYPE));

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
    }
}
