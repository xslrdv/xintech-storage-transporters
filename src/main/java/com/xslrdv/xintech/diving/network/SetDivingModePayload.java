package com.xslrdv.xintech.diving.network;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.item.DivingHelmetItem;
import com.xslrdv.xintech.diving.item.DivingMode;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetDivingModePayload(DivingMode mode) implements CustomPacketPayload {

    public static final Type<SetDivingModePayload> TYPE =
            new Type<>(Diving.id("set_mode"));

    public static final StreamCodec<ByteBuf, SetDivingModePayload> STREAM_CODEC = StreamCodec.composite(
            DivingMode.STREAM_CODEC,
            payload -> payload.mode(),
            SetDivingModePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetDivingModePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            ItemStack target = ItemStack.EMPTY;

            ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
            if (head.getItem() instanceof DivingHelmetItem) {
                target = head;
            } else {
                ItemStack main = player.getMainHandItem();
                if (main.getItem() instanceof DivingHelmetItem) {
                    target = main;
                }
            }

            if (!target.isEmpty()) {
                DivingHelmetItem.setMode(target, payload.mode());
                DivingMode appliedMode = DivingHelmetItem.getMode(target);
                player.sendOverlayMessage(
                        Component.translatable(
                                "tooltip." + Diving.MODID + ".mode",
                                appliedMode.getDisplayName()
                        )
                );
            }
        });
    }
}
