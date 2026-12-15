package com.xslrdv.xintech.diving.menu;

import com.xslrdv.xintech.diving.block.entity.MiniOxygenatorBlockEntity;
import com.xslrdv.xintech.diving.registry.ModMenus;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class MiniOxygenatorMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    // Client
    public MiniOxygenatorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
            containerId,
            playerInventory,
            new SimpleContainer(MiniOxygenatorBlockEntity.CONTAINER_SIZE),
            new SimpleContainerData(9)
        );
    }

    // Server
    public MiniOxygenatorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.MINI_OXYGENATOR.get(), containerId);
        checkContainerSize(container, MiniOxygenatorBlockEntity.CONTAINER_SIZE);
        checkContainerDataCount(data, 9);
        this.container = container;
        this.data = data;

        // Слот 0: ведра / контейнеры воды (28x35)
        this.addSlot(new Slot(container, MiniOxygenatorBlockEntity.WATER_INPUT_SLOT, 28, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return MiniOxygenatorBlockEntity.hasWater(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Слот 1: контейнеры энергии для зарядки блока (142x35)
        this.addSlot(new Slot(container, MiniOxygenatorBlockEntity.ENERGY_INPUT_SLOT, 142, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return MiniOxygenatorBlockEntity.hasExtractableEnergy(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Слот 2: шлем для зарядки кислородом (91x35)
        this.addSlot(new Slot(container, MiniOxygenatorBlockEntity.GAS_CHARGE_SLOT, 91, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return MiniOxygenatorBlockEntity.canChargeGasItem(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(data);
    }

    public int getEnergyAmount() {
        return (this.data.get(0) & 0xFFFF) | (this.data.get(1) << 16);
    }

    public int getEnergyCapacity() {
        return (this.data.get(2) & 0xFFFF) | (this.data.get(3) << 16);
    }

    public int getWaterAmount() {
        return this.data.get(4);
    }

    public int getWaterCapacity() {
        return this.data.get(5);
    }

    public int getGasAmount() {
        return this.data.get(6);
    }

    public int getGasCapacity() {
        return this.data.get(7);
    }

    public boolean hasWaterBelow() {
        return this.data.get(8) != 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        int machineSlots = MiniOxygenatorBlockEntity.CONTAINER_SIZE; // 3 (индексы 0, 1, 2)
        int playerInvStart = machineSlots; // 3
        int playerHotbarStart = playerInvStart + 27; // 30
        int playerInvEnd = playerHotbarStart + 9; // 39

        if (index < machineSlots) {
            if (!moveItemStackTo(sourceStack, playerInvStart, playerInvEnd, true)) return ItemStack.EMPTY;
        } else if (MiniOxygenatorBlockEntity.hasWater(sourceStack)) {
            if (!moveItemStackTo(sourceStack, MiniOxygenatorBlockEntity.WATER_INPUT_SLOT, MiniOxygenatorBlockEntity.WATER_INPUT_SLOT + 1, false)) return ItemStack.EMPTY;
        } else if (MiniOxygenatorBlockEntity.hasExtractableEnergy(sourceStack)) {
            if (!moveItemStackTo(sourceStack, MiniOxygenatorBlockEntity.ENERGY_INPUT_SLOT, MiniOxygenatorBlockEntity.ENERGY_INPUT_SLOT + 1, false)) return ItemStack.EMPTY;
        } else if (MiniOxygenatorBlockEntity.canChargeGasItem(sourceStack)) {
            if (!moveItemStackTo(sourceStack, MiniOxygenatorBlockEntity.GAS_CHARGE_SLOT, MiniOxygenatorBlockEntity.GAS_CHARGE_SLOT + 1, false)) return ItemStack.EMPTY;
        } else if (index < playerHotbarStart) {
            if (!moveItemStackTo(sourceStack, playerHotbarStart, playerInvEnd, false)) return ItemStack.EMPTY;
        } else if (index < playerInvEnd) {
            if (!moveItemStackTo(sourceStack, playerInvStart, playerHotbarStart, false)) return ItemStack.EMPTY;
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}
