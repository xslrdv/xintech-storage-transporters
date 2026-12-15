package com.xslrdv.xintech.diving.registry;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.block.MiniOxygenatorBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Diving.MODID);

    public static final DeferredBlock<Block> MINI_OXYGENATOR = BLOCKS.registerBlock(
        "mini_oxygenator",
        props -> new MiniOxygenatorBlock(props
            .mapColor(MapColor.DEEPSLATE)
            .strength(3.5f, 6f)
            .requiresCorrectToolForDrops()
            .sound(SoundType.DEEPSLATE)
            .noOcclusion())
    );

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
