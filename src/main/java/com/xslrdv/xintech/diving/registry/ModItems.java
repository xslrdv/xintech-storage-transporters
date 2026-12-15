package com.xslrdv.xintech.diving.registry;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.item.DivingHelmetItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Diving.MODID);

    public static final DeferredItem<Item> DIVING_HELMET = ITEMS.registerItem("diving_helmet", DivingHelmetItem::new);
                
    public static final DeferredItem<BlockItem> MINI_OXYGENATOR = ITEMS.registerSimpleBlockItem(
        "mini_oxygenator",
        ModBlocks.MINI_OXYGENATOR
    );
    
    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
