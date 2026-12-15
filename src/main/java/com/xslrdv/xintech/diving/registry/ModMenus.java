package com.xslrdv.xintech.diving.registry;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.menu.MiniOxygenatorMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, Diving.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<MiniOxygenatorMenu>> MINI_OXYGENATOR =
            MENUS.register("mini_oxygenator", () -> IMenuTypeExtension.create(MiniOxygenatorMenu::new));

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
