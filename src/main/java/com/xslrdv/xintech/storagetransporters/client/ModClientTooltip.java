package com.xslrdv.xintech.storagetransporters.client;

import com.xslrdv.xintech.storagetransporters.StorageTransporters;
import com.xslrdv.xintech.storagetransporters.block.entity.EnergyContainerBlockEntity;
import com.xslrdv.xintech.storagetransporters.block.entity.EnergyTransporterBlockEntity;
import com.xslrdv.xintech.storagetransporters.block.entity.FluidContainerBlockEntity;
import com.xslrdv.xintech.storagetransporters.block.entity.FluidTransporterBlockEntity;
import com.xslrdv.xintech.storagetransporters.block.entity.ItemClusterBlockEntity;
import com.xslrdv.xintech.storagetransporters.block.entity.ItemContainerBlockEntity;
import com.xslrdv.xintech.storagetransporters.block.entity.ItemTransporterBlockEntity;
import com.xslrdv.xintech.storagetransporters.registry.ModBlocks;
import com.xslrdv.xintech.storagetransporters.registry.ModDataComponents;
import com.xslrdv.xintech.storagetransporters.registry.ModItems;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

@EventBusSubscriber(modid = StorageTransporters.MODID, value = Dist.CLIENT)
public class ModClientTooltip {

    private static final String TOOLTIP_PREFIX = "tooltip." + StorageTransporters.MODID + ".";

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (stack.is(ModBlocks.ITEM_CONTAINER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(TOOLTIP_PREFIX + "item_container", ItemContainerBlockEntity.CONTAINER_SIZE)
                    .withStyle(ChatFormatting.GRAY)
            );
        }

        if (stack.is(ModBlocks.ITEM_CLUSTER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    TOOLTIP_PREFIX + "item_cluster",
                    AmountFormatter.format(ItemClusterBlockEntity.MAX_STACK_SIZE)
                ).withStyle(ChatFormatting.GRAY)
            );
        }

        if (stack.is(ModBlocks.ITEM_TRANSPORTER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    TOOLTIP_PREFIX + "item_transfer",
                    ItemTransporterBlockEntity.MAX_EXTRACT_AMOUNT
                ).withStyle(ChatFormatting.GRAY)
            );
        }

        if (stack.is(ModBlocks.FLUID_CONTAINER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    TOOLTIP_PREFIX + "capacity",
                    AmountFormatter.formatFluid(FluidContainerBlockEntity.CAPACITY)
                ).withStyle(ChatFormatting.GRAY)
            );

            SimpleFluidContent content = stack.get(ModDataComponents.STORED_FLUID.get());
            if (content != null && !content.isEmpty()) {
                FluidStack fluid = content.copy();
                
                ChatFormatting textColor = fluid.is(FluidTags.LAVA) 
                    ? ChatFormatting.GOLD 
                    : ChatFormatting.AQUA;

                event.getToolTip().add(
                    Component.translatable(
                        TOOLTIP_PREFIX + "stored_fluid",
                        fluid.getHoverName(),
                        AmountFormatter.formatFluid(fluid.getAmount(), FluidContainerBlockEntity.CAPACITY)
                    ).withStyle(textColor)
                );
            }
        }

        if (stack.is(ModBlocks.FLUID_TRANSPORTER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    TOOLTIP_PREFIX + "fluid_transfer",
                    AmountFormatter.format(FluidTransporterBlockEntity.MAX_EXTRACT_AMOUNT)
                ).withStyle(ChatFormatting.GRAY)
            );
        }

        if (stack.is(ModBlocks.ENERGY_CONTAINER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    TOOLTIP_PREFIX + "capacity",
                    AmountFormatter.formatEnergy(EnergyContainerBlockEntity.CAPACITY)
                ).withStyle(ChatFormatting.GRAY)
            );

            event.getToolTip().add(
                Component.translatable(
                    TOOLTIP_PREFIX + "energy_transfer",
                    AmountFormatter.format(EnergyContainerBlockEntity.MAX_TRANSFER)
                ).withStyle(ChatFormatting.GRAY)
            );

            Integer stored = stack.get(ModDataComponents.STORED_ENERGY.get());
            if (stored != null && stored > 0) {
                event.getToolTip().add(
                    Component.translatable(
                        TOOLTIP_PREFIX + "stored_energy",
                        AmountFormatter.formatEnergy(stored, EnergyContainerBlockEntity.CAPACITY)
                    ).withStyle(ChatFormatting.RED)
                );
            }
        }

        if (stack.is(ModBlocks.ENERGY_TRANSPORTER.get().asItem())) {
            event.getToolTip().add(
                Component.translatable(
                    TOOLTIP_PREFIX + "energy_transfer",
                    AmountFormatter.formatEnergy(EnergyTransporterBlockEntity.MAX_EXTRACT_AMOUNT)
                ).withStyle(ChatFormatting.GRAY)
            );
        }

        if (stack.is(ModItems.WRENCH.get())) {
            event.getToolTip().add(
                Component.translatable(TOOLTIP_PREFIX + "wrench.desc")
                    .withStyle(ChatFormatting.GRAY)
            );
            event.getToolTip().add(
                Component.translatable(TOOLTIP_PREFIX + "wrench.modes")
                    .withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
