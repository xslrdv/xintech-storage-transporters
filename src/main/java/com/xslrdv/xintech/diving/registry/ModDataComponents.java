package com.xslrdv.xintech.diving.registry;

import com.mojang.serialization.Codec;
import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.item.DivingMode;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Diving.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> STORED_GAS =
        DATA_COMPONENTS.registerComponentType(
            "stored_gas",
            builder -> builder
                .persistent(SimpleFluidContent.CODEC)
                .networkSynchronized(SimpleFluidContent.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> STORED_FLUID =
        DATA_COMPONENTS.registerComponentType(
            "stored_fluid",
            builder -> builder
                .persistent(SimpleFluidContent.CODEC)
                .networkSynchronized(SimpleFluidContent.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_ENERGY =
        DATA_COMPONENTS.registerComponentType(
            "stored_energy",
            builder -> builder
                .persistent(Codec.INT)
                .networkSynchronized(ByteBufCodecs.VAR_INT)
        );

    // Компоненты для diving_helmet
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DivingMode>> MODE =
        DATA_COMPONENTS.registerComponentType(
            "mode",
            builder -> builder
                .persistent(DivingMode.CODEC)
                .networkSynchronized(DivingMode.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> MODULES =
        DATA_COMPONENTS.registerComponentType(
            "modules",
            builder -> builder
                .persistent(ItemContainerContents.CODEC)
                .networkSynchronized(ItemContainerContents.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Identifier>>> DISABLED_MODULES =
        DATA_COMPONENTS.registerComponentType(
            "disabled_modules",
            builder -> builder
                .persistent(Identifier.CODEC.listOf())
                .networkSynchronized(Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()))
        );

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
    }
}
