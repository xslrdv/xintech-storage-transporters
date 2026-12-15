/*
 * X in Tech: Diving - ...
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

package com.xslrdv.xintech.diving;

import com.xslrdv.xintech.diving.network.SetDivingModePayload;
import com.xslrdv.xintech.diving.registry.ModBlockEntities;
import com.xslrdv.xintech.diving.registry.ModBlocks;
import com.xslrdv.xintech.diving.registry.ModCapabilities;
import com.xslrdv.xintech.diving.registry.ModCreativeTabs;
import com.xslrdv.xintech.diving.registry.ModDataComponents;
import com.xslrdv.xintech.diving.registry.ModFluids;
import com.xslrdv.xintech.diving.registry.ModItems;
import com.xslrdv.xintech.diving.registry.ModMenus;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(Diving.MODID)
public class Diving {
    public static final String MODID = "xintech_diving";

    public Diving(IEventBus modEventBus) {
        ModDataComponents.register(modEventBus);
        ModFluids.register(modEventBus);

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);

        ModMenus.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModCapabilities.register(modEventBus);

        modEventBus.addListener(this::registerPayloads);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                SetDivingModePayload.TYPE,
                SetDivingModePayload.STREAM_CODEC,
                SetDivingModePayload::handle
        );
    }
        
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
