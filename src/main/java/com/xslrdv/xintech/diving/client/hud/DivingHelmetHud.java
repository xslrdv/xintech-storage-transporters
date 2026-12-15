package com.xslrdv.xintech.diving.client.hud;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.item.DivingHelmetItem;
import com.xslrdv.xintech.diving.item.DivingMode;
import com.xslrdv.xintech.diving.registry.ModFluids;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public class DivingHelmetHud {

    private static final Identifier DISINTEGRATOR_ID =
            Identifier.fromNamespaceAndPath("xintech_disintegrator", "disintegrator");

    public static float DISINTEGRATOR_HUD_OFFSET_Y = 30.0f;

    public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        ItemStack helmetStack = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(helmetStack.getItem() instanceof DivingHelmetItem)) return;

        DivingMode mode = DivingHelmetItem.getMode(helmetStack);

        int stored = DivingHelmetItem.getStoredOxygenAmount(helmetStack);
        int capacity = Math.max(1, DivingHelmetItem.getCapacity(helmetStack));
        int percent = Math.round((stored * 100.0f) / capacity);

        Font font = mc.font;

        Component modeLine = Component.translatable(
                "tooltip." + Diving.MODID + ".diving_helmet.mode",
                mode.getDisplayName()
        );

        Component gasName = FluidResource.of(ModFluids.OXYGEN.get()).getHoverName();

        Component oxygenLine = Component.translatable(
                "tooltip." + Diving.MODID + ".stored_gas",
                gasName,
                percent + "%"
        );

        float scale = 0.7f;
        float scaledLineHeight = font.lineHeight * scale;

        int marginLeft = 3;
        int marginBottom = 3;
        float gap = 2.0f;

        float x = marginLeft;
        float yBottom = g.guiHeight() - marginBottom;

        if (isHoldingDisintegrator(player)) {
            yBottom -= DISINTEGRATOR_HUD_OFFSET_Y;
        }

        float oxygenY = yBottom - scaledLineHeight;
        float modeY = oxygenY - scaledLineHeight - gap;

        drawScaledText(g, font, modeLine, x, modeY, scale, 0xFFFFFFFF);   // whine (mod)
        drawScaledText(g, font, oxygenLine, x, oxygenY, scale, 0xFF55FFFF); // aqua (oxygen)
    }

    private static boolean isHoldingDisintegrator(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.isEmpty()) return false;
        Identifier id = BuiltInRegistries.ITEM.getKey(mainHand.getItem());
        return DISINTEGRATOR_ID.equals(id);
    }

    private static void drawScaledText(GuiGraphicsExtractor g, Font font, Component text,
                                       float x, float y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, text, 0, 0, color, true);
        g.pose().popMatrix();
    }
}
