package com.xslrdv.xintech.diving.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class ModCreativeTabs {
    private static final ResourceKey<CreativeModeTab> XINTECH_TAB = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("xintech", "xintech_creative_tab"));

    private static void onBuildContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(XINTECH_TAB)) {
            event.accept(ModItems.DIVING_HELMET.get());
            event.accept(ModItems.MINI_OXYGENATOR.get());
        }
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModCreativeTabs::onBuildContents);
    }
}
