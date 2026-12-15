package com.xslrdv.xintech.diving.item;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.registry.ModDataComponents;
import com.xslrdv.xintech.diving.registry.ModFluids;
import com.xslrdv.xintech.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class DivingHelmetItem extends Item {

    public static final int BASE_GAS_CAPACITY = 4_000; // 4K mB
    public static final int OXYGEN_CONSUME_PER_TICK = 1; //20 mB/s = ~3.3 min on 4K mB
    public static final TagKey<Fluid> OXYGEN_TAG = FluidTags.create(Identifier.fromNamespaceAndPath("c", "oxygen"));

    public DivingHelmetItem(Properties props) {
        super(props
            .stacksTo(1)
            .equippable(EquipmentSlot.HEAD)
            .component(ModDataComponents.MODE.get(), DivingMode.OFF)
            .component(ModDataComponents.STORED_GAS.get(), SimpleFluidContent.EMPTY)
            .component(ModDataComponents.MODULES.get(), ItemContainerContents.EMPTY)
            .component(ModDataComponents.DISABLED_MODULES.get(), List.of())
        );
    }

    //#region Gas (Oxygen)
    public static int getCapacity(ItemStack stack) {
        return BASE_GAS_CAPACITY;
    }

    public static FluidStack getStoredGas(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(ModDataComponents.STORED_GAS.get(), SimpleFluidContent.EMPTY);
        return content.copy();
    }

    public static int getStoredOxygenAmount(ItemStack stack) {
        FluidStack gas = getStoredGas(stack);
        if (gas.isEmpty() || !isOxygen(gas)) {
            return 0;
        }
        return Mth.clamp(gas.getAmount(), 0, getCapacity(stack));
    }

    public static void setStoredOxygen(ItemStack stack, int amount) {
        int clamped = Mth.clamp(amount, 0, getCapacity(stack));
        if (clamped <= 0) {
            stack.set(ModDataComponents.STORED_GAS.get(), SimpleFluidContent.EMPTY);
        } else {
            stack.set(
                ModDataComponents.STORED_GAS.get(),
                SimpleFluidContent.copyOf(new FluidStack(ModFluids.OXYGEN.get(), clamped))
            );
        }
    }

    public static boolean hasOxygen(ItemStack stack, int amount) {
        return getStoredOxygenAmount(stack) >= amount;
    }

    public static boolean consumeOxygen(ItemStack stack, int amount) {
        int stored = getStoredOxygenAmount(stack);
        if (stored < amount) {
            return false;
        }
        setStoredOxygen(stack, stored - amount);
        return true;
    }

    public static boolean isOxygen(FluidStack fluidStack) {
        return !fluidStack.isEmpty() && (fluidStack.is(ModFluids.OXYGEN.get()) || fluidStack.is(OXYGEN_TAG));
    }
    //#endregion

    //#region Gas scale on item
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int oxygen = getStoredOxygenAmount(stack);
        int capacity = getCapacity(stack);
        if (capacity <= 0) return 0;
        return Math.round(13.0F * oxygen / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x55FFFF; // AQUA
    }
    //#endregion

    //#region Mode
    public static DivingMode getMode(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.MODE.get(), DivingMode.OFF);
    }

    public static void setMode(ItemStack stack, DivingMode mode) {
        stack.set(ModDataComponents.MODE.get(), mode);
    }

    public static void cycleMode(ItemStack stack) {
        setMode(stack, getMode(stack).next());
    }

    public static boolean isActive(ItemStack stack) {
        return getMode(stack) == DivingMode.ON;
    }
    //#endregion

    //#region Modules
    public static boolean isModuleEnabled(ItemStack stack, Item moduleItem) {
        Identifier id = BuiltInRegistries.ITEM.getKey(moduleItem);
        return !stack.getOrDefault(ModDataComponents.DISABLED_MODULES.get(), List.of()).contains(id);
    }

    public static void setModuleEnabled(ItemStack stack, Item moduleItem, boolean enabled) {
        Identifier id = BuiltInRegistries.ITEM.getKey(moduleItem);
        List<Identifier> current = new ArrayList<>(stack.getOrDefault(ModDataComponents.DISABLED_MODULES.get(), List.of()));
        if (enabled) {
            current.remove(id);
        } else if (!current.contains(id)) {
            current.add(id);
        }
        stack.set(ModDataComponents.DISABLED_MODULES.get(), List.copyOf(current));
    }

    public static void toggleModule(ItemStack stack, Item moduleItem) {
        setModuleEnabled(stack, moduleItem, !isModuleEnabled(stack, moduleItem));
    }

    private static int getInstalledModuleCount(ItemStack stack, Item targetModule) {
        ItemContainerContents contents = stack.getOrDefault(
            ModDataComponents.MODULES.get(), ItemContainerContents.EMPTY
        );
        int count = 0;
        for (ItemStackTemplate template : contents.nonEmptyItems()) {
            if (template.item().value() == targetModule) {
                count += template.count();
            }
        }
        return count;
    }
    //#endregion

    //#region Damage & Tick
    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @org.jetbrains.annotations.Nullable T entity, Consumer<ItemStack> onBroken) {
        return 0;
    }

    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, Entity entity, @org.jetbrains.annotations.Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (stack.has(DataComponents.DAMAGE)) {
            stack.remove(DataComponents.DAMAGE);
        }
    }
    //#endregion

    //#region Tooltip
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        tooltipAdder.accept(
            Component.translatable("item." + Diving.MODID + ".diving_helmet.desc")
                .withStyle(ChatFormatting.GRAY)
        );

        DivingMode mode = getMode(stack);
        tooltipAdder.accept(
            Component.translatable(
                "tooltip." + Diving.MODID + ".mode",
                mode.getDisplayName()
            ).withStyle(ChatFormatting.GOLD)
        );

        FluidStack storedGas = getStoredGas(stack);
        Component gasName = storedGas.isEmpty()
                ? FluidResource.of(ModFluids.OXYGEN.get()).getHoverName()
                : storedGas.getHoverName();

        tooltipAdder.accept(
            Component.translatable(
                "tooltip." + Diving.MODID + ".stored_gas",
                gasName,
                AmountFormatter.formatFluid(getStoredOxygenAmount(stack), getCapacity(stack))
            ).withStyle(ChatFormatting.AQUA)
        );

        List<Component> modules = new ArrayList<>();
        // Сюда позже добавишь модули через addModuleToTooltip(...)

        if (!modules.isEmpty()) {
            Component joinedModules = ComponentUtils.formatList(modules, Component.literal(", "));
            tooltipAdder.accept(
                Component.translatable("tooltip." + Diving.MODID + ".modules", joinedModules)
                    .withStyle(ChatFormatting.GRAY)
            );
        }
    }

    private static void addModuleToTooltip(ItemStack stack, List<Component> modules, Item moduleItem, String moduleKey, int maxCount) {
        int count = Mth.clamp(getInstalledModuleCount(stack, moduleItem), 0, maxCount);
        if (count > 0) {
            modules.add(formatModule(stack, moduleItem, moduleKey, count));
        }
    }

    private static Component formatModule(ItemStack stack, Item moduleItem, String moduleKey, int count) {
        MutableComponent name = Component.translatable("module." + Diving.MODID + "." + moduleKey);
        if (count > 1) {
            name.append(" x" + count);
        }
        if (!isModuleEnabled(stack, moduleItem)) {
            name.withStyle(ChatFormatting.DARK_RED);
        }
        return name;
    }
    //#endregion

    //#region Capability
    public static class ChargeOnlyGasHandler extends net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler {
        public ChargeOnlyGasHandler(net.neoforged.neoforge.transfer.access.ItemAccess access, int capacity) {
            super(access, ModDataComponents.STORED_GAS.get(), capacity);
        }

        @Override
        public boolean isValid(int index, net.neoforged.neoforge.transfer.fluid.FluidResource resource) {
            return isOxygen(resource.toStack(1));
        }

        @Override
        public int extract(int index, net.neoforged.neoforge.transfer.fluid.FluidResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
            return 0;
        }
    }
    //#endregion
}
