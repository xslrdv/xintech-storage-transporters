package com.xslrdv.xintech.diving.registry;

import com.xslrdv.xintech.diving.item.DivingHelmetItem;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class ModCapabilities {

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
            Capabilities.Fluid.ITEM,
            (stack, access) -> new DivingHelmetItem.ChargeOnlyGasHandler(
                access,
                DivingHelmetItem.getCapacity(stack)
            ),
            ModItems.DIVING_HELMET.get()
        );

        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.MINI_OXYGENATOR.get(),
            (be, side) -> be.getEnergyHandlerForSide(side)
        );
        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.MINI_OXYGENATOR.get(),
            (be, side) -> be.getFluidHandlerForSide(side)
        );
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModCapabilities::registerCapabilities);
    }
}
