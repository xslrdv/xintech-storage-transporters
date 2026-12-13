package com.xslrdv.xintech.storagetransporters.client;

import com.xslrdv.xintech.storagetransporters.StorageTransporters;
import com.xslrdv.xintech.storagetransporters.registry.ModBlockEntities;
import com.xslrdv.xintech.storagetransporters.registry.ModMenus;
import com.xslrdv.xintech.storagetransporters.client.model.StoredFluidProperty;
import com.xslrdv.xintech.storagetransporters.client.renderer.FluidContainerItemRenderer;
import com.xslrdv.xintech.storagetransporters.client.renderer.FluidContainerRenderer;
import com.xslrdv.xintech.storagetransporters.client.renderer.ItemClusterBlockEntityRenderer;
import com.xslrdv.xintech.storagetransporters.client.screen.EnergyContainerScreen;
import com.xslrdv.xintech.storagetransporters.client.screen.FluidContainerScreen;
import com.xslrdv.xintech.storagetransporters.client.screen.ItemClusterScreen;
import com.xslrdv.xintech.storagetransporters.client.screen.ItemContainerScreen;

import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

@EventBusSubscriber(modid = StorageTransporters.MODID, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ITEM_CONTAINER.get(), ItemContainerScreen::new);
        event.register(ModMenus.ITEM_CLUSTER.get(), ItemClusterScreen::new);
        event.register(ModMenus.FLUID_CONTAINER.get(), FluidContainerScreen::new);
        event.register(ModMenus.ENERGY_CONTAINER.get(), EnergyContainerScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.ITEM_CLUSTER.get(), ItemClusterBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_CONTAINER.get(), FluidContainerRenderer::new);
    }

    @SubscribeEvent
    public static void registerSelectProperties(RegisterSelectItemModelPropertyEvent event) {
        event.register(
                Identifier.fromNamespaceAndPath(StorageTransporters.MODID, "stored_fluid"),
                StoredFluidProperty.TYPE
        );
    }

    @SubscribeEvent
    public static void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(
                Identifier.fromNamespaceAndPath(StorageTransporters.MODID, "fluid_container_fluid"),
                FluidContainerItemRenderer.Unbaked.MAP_CODEC
        );
    }
}
