package com.xslrdv.xintech.diving.client;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.client.hud.DivingHelmetHud;
import com.xslrdv.xintech.diving.client.screen.MiniOxygenatorScreen;
import com.xslrdv.xintech.diving.registry.ModMenus;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Diving.MODID, value = Dist.CLIENT)
public class ModClientEvents {
    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
            VanillaGuiLayers.HOTBAR,
            Diving.id("diving_helmet_hud"),
            DivingHelmetHud::render
        );
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MINI_OXYGENATOR.get(), MiniOxygenatorScreen::new);
    }
}
