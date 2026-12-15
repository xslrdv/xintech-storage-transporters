package com.xslrdv.xintech.diving.item;

import com.mojang.serialization.Codec;
import com.xslrdv.xintech.diving.Diving;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import java.util.function.IntFunction;

public enum DivingMode implements StringRepresentable {
    OFF(0, "off"),
    ON(1, "on");

    public static final int COLOR = 0xFFFFFFFF; // white

    public static final IntFunction<DivingMode> BY_ID =
        ByIdMap.continuous(mode -> mode.getId(), values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final Codec<DivingMode> CODEC = StringRepresentable.fromEnum(DivingMode::values);
    public static final StreamCodec<ByteBuf, DivingMode> STREAM_CODEC =
        ByteBufCodecs.idMapper(BY_ID, mode -> mode.getId());

    private final int id;
    private final String name;

    DivingMode(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }

    public int getColor() { return COLOR; }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Component getDisplayName() {
        return Component.translatable("mode." + Diving.MODID + "." + name).withColor(COLOR);
    }

    public DivingMode next() {
        return this == OFF ? ON : OFF;
    }
}
