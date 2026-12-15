package com.xslrdv.xintech.diving.client.screen;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.menu.MiniOxygenatorMenu;
import com.xslrdv.xintech.diving.registry.ModFluids;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import java.util.List;
import java.util.Optional;

public class MiniOxygenatorScreen extends AbstractContainerScreen<MiniOxygenatorMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Diving.MODID, "textures/gui/mini_oxygenator.png");

    private static final int WATER_GAUGE_X = 8;
    private static final int WATER_GAUGE_Y = 21;
    private static final int WATER_GAUGE_WIDTH = 14;
    private static final int WATER_GAUGE_HEIGHT = 43;
    private static final int WATER_TEX_U = 177;
    private static final int WATER_TEX_V = 1;

    private static final int OXY_GAUGE_X = 71;
    private static final int OXY_GAUGE_Y = 21;
    private static final int OXY_GAUGE_WIDTH = 14;
    private static final int OXY_GAUGE_HEIGHT = 43;
    private static final int OXY_TEX_U = 197;
    private static final int OXY_TEX_V = 1;

    private static final int ENERGY_GAUGE_X = 164;
    private static final int ENERGY_GAUGE_Y = 21;
    private static final int ENERGY_GAUGE_WIDTH = 4;
    private static final int ENERGY_GAUGE_HEIGHT = 43;
    private static final int ENERGY_TEX_U = 192;
    private static final int ENERGY_TEX_V = 1;

    public MiniOxygenatorScreen(MiniOxygenatorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        // Шкала воды
        extractVerticalGauge(
            guiGraphics,
            x + WATER_GAUGE_X, y + WATER_GAUGE_Y,
            WATER_TEX_U, WATER_TEX_V,
            WATER_GAUGE_WIDTH, WATER_GAUGE_HEIGHT,
            this.menu.getWaterAmount(), this.menu.getWaterCapacity()
        );

        // Шкала кислорода
        extractVerticalGauge(
            guiGraphics,
            x + OXY_GAUGE_X, y + OXY_GAUGE_Y,
            OXY_TEX_U, OXY_TEX_V,
            OXY_GAUGE_WIDTH, OXY_GAUGE_HEIGHT,
            this.menu.getGasAmount(), this.menu.getGasCapacity()
        );

        // Шкала энергии
        extractVerticalGauge(
            guiGraphics,
            x + ENERGY_GAUGE_X, y + ENERGY_GAUGE_Y,
            ENERGY_TEX_U, ENERGY_TEX_V,
            ENERGY_GAUGE_WIDTH, ENERGY_GAUGE_HEIGHT,
            this.menu.getEnergyAmount(), this.menu.getEnergyCapacity()
        );
    }

    private void extractVerticalGauge(GuiGraphicsExtractor guiGraphics, int x, int y, int texU, int texV, int width, int height, int amount, int capacity) {
        if (amount <= 0 || capacity <= 0) {
            return;
        }

        int filledHeight = (int) Math.ceil((double) amount / capacity * height);
        filledHeight = Math.min(filledHeight, height);
        if (filledHeight <= 0) {
            return;
        }

        int yOffset = height - filledHeight;

        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                x, y + yOffset,
                texU, texV + yOffset,
                width, filledHeight,
                256, 256
        );
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractTooltip(guiGraphics, mouseX, mouseY);

        // Тултип воды
        if (this.isHovering(WATER_GAUGE_X, WATER_GAUGE_Y, WATER_GAUGE_WIDTH, WATER_GAUGE_HEIGHT, mouseX, mouseY)) {
            int amount = this.menu.getWaterAmount();
            int capacity = this.menu.getWaterCapacity();

            Component name = amount <= 0
                ? Component.translatable("gui." + Diving.MODID + ".empty")
                : FluidResource.of(Fluids.WATER).getHoverName();

            List<Component> tooltip = List.of(
                name,
                Component.literal(AmountFormatter.formatFluid(amount, capacity)).withStyle(ChatFormatting.GRAY)
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }

        // Тултип кислорода
        if (this.isHovering(OXY_GAUGE_X, OXY_GAUGE_Y, OXY_GAUGE_WIDTH, OXY_GAUGE_HEIGHT, mouseX, mouseY)) {
            int amount = this.menu.getGasAmount();
            int capacity = this.menu.getGasCapacity();

            Component name = amount <= 0
                ? Component.translatable("gui." + Diving.MODID + ".empty")
                : FluidResource.of(ModFluids.OXYGEN.get()).getHoverName();

            List<Component> tooltip = List.of(
                name,
                Component.literal(AmountFormatter.formatFluid(amount, capacity)).withStyle(ChatFormatting.GRAY)
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }

        // Тултип энергии
        if (this.isHovering(ENERGY_GAUGE_X, ENERGY_GAUGE_Y, ENERGY_GAUGE_WIDTH, ENERGY_GAUGE_HEIGHT, mouseX, mouseY)) {
            int amount = this.menu.getEnergyAmount();
            int capacity = this.menu.getEnergyCapacity();

            List<Component> tooltip = List.of(
                Component.translatable("gui." + Diving.MODID + ".energy"),
                Component.literal(AmountFormatter.formatEnergy(amount, capacity)).withStyle(ChatFormatting.GRAY)
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }
}
