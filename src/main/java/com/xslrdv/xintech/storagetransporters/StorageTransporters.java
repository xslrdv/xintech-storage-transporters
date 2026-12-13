/*
 * X in Tech: Storage & Transporters - A mod adding Storage and Transporters (Pipes) - a balanced, industrial-style logistics solution to manage items, fluids, and Forge Energy (FE) for your tools, equipment, energy storage, machines, factories, and tech setups. Part of the X in Tech series.
 * Copyright (C) 2026 xslrdv
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.xslrdv.xintech.storagetransporters;

import com.xslrdv.xintech.storagetransporters.registry.ModBlockEntities;
import com.xslrdv.xintech.storagetransporters.registry.ModBlocks;
import com.xslrdv.xintech.storagetransporters.registry.ModCapabilities;
import com.xslrdv.xintech.storagetransporters.registry.ModCreativeTabs;
import com.xslrdv.xintech.storagetransporters.registry.ModDataComponents;
import com.xslrdv.xintech.storagetransporters.registry.ModItems;
import com.xslrdv.xintech.storagetransporters.registry.ModMenus;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(StorageTransporters.MODID)
public class StorageTransporters {
    public static final String MODID = "xintech_storage_transporters";

    public StorageTransporters(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModCapabilities.register(modEventBus);
        ModDataComponents.register(modEventBus);
    }
    
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
