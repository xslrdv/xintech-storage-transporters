package com.xslrdv.xintech.diving.block.entity;

import com.xslrdv.xintech.diving.Diving;
import com.xslrdv.xintech.diving.block.MiniOxygenatorBlock;
import com.xslrdv.xintech.diving.item.DivingHelmetItem;
import com.xslrdv.xintech.diving.menu.MiniOxygenatorMenu;
import com.xslrdv.xintech.diving.registry.ModBlockEntities;
import com.xslrdv.xintech.diving.registry.ModDataComponents;
import com.xslrdv.xintech.diving.registry.ModFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import org.jetbrains.annotations.Nullable;

public class MiniOxygenatorBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
    public static final int WATER_INPUT_SLOT = 0;
    public static final int ENERGY_INPUT_SLOT = 1;
    public static final int GAS_CHARGE_SLOT = 2;
    public static final int CONTAINER_SIZE = 3;

    public static final int ENERGY_CAPACITY = 10_000;
    public static final int MAX_ENERGY_RECEIVE = 250; // FE/t
    public static final int WATER_CAPACITY = 4_000; // mB, 4 bucket water
    public static final int GAS_CAPACITY = 4_000; // mB Oxygen

    public static final int PUMP_WATER_PER_SECOND = 1000; // get water from down mB
    public static final int ENERGY_COST_PER_TICK = 20;       // Расход энергии на электролиз (20 FE/t)
    public static final int WATER_CONSUME_MB_PER_TICK = 5;   // Расход воды на электролиз (5 mB/t)
    public static final int OXYGEN_PRODUCE_MB_PER_TICK = 10; // Выработка кислорода (10 mB/t = 200 mB/s)
    public static final int MAX_GAS_CHARGE_RATE = 50;        // Скорость заправки шлема (50 mB/t = 1 000 mB/s)

    private static final int[] NO_SLOTS = new int[0];

    private boolean hasWaterBelow = false;
    private int scanCooldown = 0;

    private final SimpleContainer inventory = new SimpleContainer(CONTAINER_SIZE) {
        @Override
        public void setChanged() {
            super.setChanged();
            MiniOxygenatorBlockEntity.this.setChanged();
        }
    };

    private final FluidStacksResourceHandler waterStorage = new FluidStacksResourceHandler(1, WATER_CAPACITY) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.isEmpty() || resource.getFluid() == Fluids.WATER;
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            super.onContentsChanged(index, previousContents);
            MiniOxygenatorBlockEntity.this.setChanged();
            MiniOxygenatorBlockEntity.this.syncToClient();
        }
    };

    private final FluidStacksResourceHandler gasStorage = new FluidStacksResourceHandler(1, GAS_CAPACITY) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.isEmpty() || resource.getFluid() == ModFluids.OXYGEN.get();
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            super.onContentsChanged(index, previousContents);
            MiniOxygenatorBlockEntity.this.setChanged();
            MiniOxygenatorBlockEntity.this.syncToClient();
        }
    };

    private final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(ENERGY_CAPACITY, MAX_ENERGY_RECEIVE, 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            MiniOxygenatorBlockEntity.this.setChanged();
        }
    };

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int energy = energyStorage.getAmountAsInt();
            return switch (index) {
                case 0 -> energy & 0xFFFF;
                case 1 -> (energy >> 16) & 0xFFFF;
                case 2 -> ENERGY_CAPACITY & 0xFFFF;
                case 3 -> (ENERGY_CAPACITY >> 16) & 0xFFFF;
                case 4 -> waterStorage.getAmountAsInt(0);
                case 5 -> WATER_CAPACITY;
                case 6 -> gasStorage.getAmountAsInt(0);
                case 7 -> GAS_CAPACITY;
                case 8 -> hasWaterBelow ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 9;
        }
    };

    public MiniOxygenatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MINI_OXYGENATOR.get(), pos, state);
    }

    private void syncToClient() {
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public Container getInventory() {
        return this.inventory;
    }

    public ResourceHandler<FluidResource> getWaterStorage() {
        return this.waterStorage;
    }

    public ResourceHandler<FluidResource> getGasStorage() {
        return this.gasStorage;
    }

    public EnergyHandler getEnergyStorage() {
        return this.energyStorage;
    }

    public boolean hasWaterBelow() {
        return this.hasWaterBelow;
    }

    public ContainerData getData() {
        return this.data;
    }

    //#region Capabilities by side
    private boolean isBackOrTop(@Nullable Direction side) {
        if (side == null || side == Direction.UP) {
            return true;
        }
        Direction facing = this.getBlockState().getValue(MiniOxygenatorBlock.FACING);
        return side == facing.getOpposite();
    }

    // Energy: ONLY INPUT from Back or Top
    @Nullable
    public EnergyHandler getEnergyHandlerForSide(@Nullable Direction side) {
        return isBackOrTop(side) ? this.energyStorage : null;
    }

    // Water: INPUT from Down, Back, or Top
    // Gas: OUTPUT from Top or Back
    @Nullable
    public ResourceHandler<FluidResource> getFluidHandlerForSide(@Nullable Direction side) {
        if (side == Direction.DOWN) {
            return this.waterOnlyInputHandler;
        }
        if (isBackOrTop(side)) {
            return this.backOrTopFluidHandler;
        }
        return null;
    }

    private final ResourceHandler<FluidResource> waterOnlyInputHandler = new ResourceHandler<>() {
        @Override
        public int size() {
            return 1;
        }

        @Override
        public FluidResource getResource(int index) {
            return waterStorage.getResource(0);
        }

        @Override
        public long getAmountAsLong(int index) {
            return waterStorage.getAmountAsLong(0);
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return waterStorage.getCapacityAsLong(0, resource);
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return waterStorage.isValid(0, resource);
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return waterStorage.insert(0, resource, amount, transaction);
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };

    private final ResourceHandler<FluidResource> backOrTopFluidHandler = new ResourceHandler<>() {
        @Override
        public int size() {
            return 2;
        }

        @Override
        public FluidResource getResource(int index) {
            return index == 0 ? waterStorage.getResource(0) : gasStorage.getResource(0);
        }

        @Override
        public long getAmountAsLong(int index) {
            return index == 0 ? waterStorage.getAmountAsLong(0) : gasStorage.getAmountAsLong(0);
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return index == 0
                    ? waterStorage.getCapacityAsLong(0, resource)
                    : gasStorage.getCapacityAsLong(0, resource);
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return index == 0
                    ? waterStorage.isValid(0, resource)
                    : gasStorage.isValid(0, resource);
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            if (index == 0) {
                return waterStorage.insert(0, resource, amount, transaction);
            }
            return 0;
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            if (index == 1) {
                return gasStorage.extract(0, resource, amount, transaction);
            }
            return 0;
        }
    };
    //#endregion

    //#region Tick
    public void tickServer() {
        if (this.level == null || this.level.isClientSide()) return;

        processWaterInputSlot();
        processEnergyInputSlot();

        if (this.scanCooldown <= 0) {
            updateWaterSourceFromBelow();
            pumpWaterFromBelow();
            this.scanCooldown = 20;
        } else {
            this.scanCooldown--;
        }

        boolean working = processElectrolysis();
        updateActiveState(working);

        chargeGasItemInSlot();
    }

    public void updateWaterSourceFromBelow() {
        if (this.level == null) return;

        BlockPos belowPos = this.worldPosition.below();
        FluidState fluidState = this.level.getFluidState(belowPos);
        boolean foundWater = fluidState.is(FluidTags.WATER) && fluidState.isSource();

        if (this.hasWaterBelow != foundWater) {
            this.hasWaterBelow = foundWater;
            this.setChanged();
        }
    }

    private void pumpWaterFromBelow() {
        if (!this.hasWaterBelow) return;

        int currentWater = this.waterStorage.getAmountAsInt(0);
        if (currentWater >= WATER_CAPACITY) return;

        try (Transaction tx = Transaction.openRoot()) {
            int inserted = this.waterStorage.insert(0, FluidResource.of(Fluids.WATER), PUMP_WATER_PER_SECOND, tx);
            if (inserted > 0) {
                tx.commit();
            }
        }
    }

    private boolean processElectrolysis() {
        int currentEnergy = this.energyStorage.getAmountAsInt();
        int currentWater = this.waterStorage.getAmountAsInt(0);
        int currentGas = this.gasStorage.getAmountAsInt(0);

        if (currentEnergy < ENERGY_COST_PER_TICK
                || currentWater < WATER_CONSUME_MB_PER_TICK
                || currentGas + OXYGEN_PRODUCE_MB_PER_TICK > GAS_CAPACITY) {
            return false;
        }

        try (Transaction tx = Transaction.openRoot()) {
            int extractedWater = this.waterStorage.extract(0, FluidResource.of(Fluids.WATER), WATER_CONSUME_MB_PER_TICK, tx);
            int insertedGas = this.gasStorage.insert(0, FluidResource.of(ModFluids.OXYGEN.get()), OXYGEN_PRODUCE_MB_PER_TICK, tx);

            if (extractedWater == WATER_CONSUME_MB_PER_TICK && insertedGas == OXYGEN_PRODUCE_MB_PER_TICK) {
                tx.commit();
                this.energyStorage.set(currentEnergy - ENERGY_COST_PER_TICK);
                this.setChanged();
                return true;
            }
        }
        return false;
    }

    private void updateActiveState(boolean working) {
        if (this.level == null) return;
        BlockState state = this.getBlockState();
        if (state.getValue(MiniOxygenatorBlock.ACTIVE) != working) {
            this.level.setBlock(this.worldPosition, state.setValue(MiniOxygenatorBlock.ACTIVE, working), 3);
        }
    }

    private void processWaterInputSlot() {
        ItemStack inputStack = this.inventory.getItem(WATER_INPUT_SLOT);
        if (inputStack.isEmpty() || inputStack.getCount() != 1) return;

        SimpleContainer tempSlot = new SimpleContainer(inputStack.copyWithCount(1));
        ItemAccess slotAccess = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(tempSlot), 0);
        ResourceHandler<FluidResource> itemFluidHandler = slotAccess.getCapability(Capabilities.Fluid.ITEM);

        if (itemFluidHandler == null) return;

        if (drainWaterFromItem(itemFluidHandler, this.waterStorage)) {
            this.inventory.setItem(WATER_INPUT_SLOT, tempSlot.getItem(0));
            this.setChanged();
        }
    }

    private static boolean drainWaterFromItem(ResourceHandler<FluidResource> source, ResourceHandler<FluidResource> target) {
        for (int i = 0; i < source.size(); i++) {
            FluidResource resource = source.getResource(i);
            if (resource.isEmpty() || !resource.is(FluidTags.WATER)) continue;

            FluidResource targetWater = FluidResource.of(Fluids.WATER);
            int maxAmount;
            try (Transaction sim = Transaction.openRoot()) {
                int canExtract = source.extract(i, resource, WATER_CAPACITY, sim);
                maxAmount = target.insert(targetWater, canExtract, sim);
            }
            if (maxAmount > 0) {
                try (Transaction tx = Transaction.openRoot()) {
                    if (source.extract(i, resource, maxAmount, tx) == maxAmount
                            && target.insert(targetWater, maxAmount, tx) == maxAmount) {
                        tx.commit();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean canChargeGasItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        SimpleContainer temp = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(temp), 0);
        ResourceHandler<FluidResource> handler = access.getCapability(Capabilities.Fluid.ITEM);
        if (handler == null) return false;

        FluidResource oxygen = FluidResource.of(ModFluids.OXYGEN.get());
        for (int i = 0; i < handler.size(); i++) {
            if (handler.isValid(i, oxygen) && handler.getCapacityAsLong(i, oxygen) > 0) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasWater(ItemStack stack) {
        if (stack.isEmpty()) return false;
        SimpleContainer temp = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(temp), 0);
        ResourceHandler<FluidResource> handler = access.getCapability(Capabilities.Fluid.ITEM);
        if (handler == null) return false;

        for (int i = 0; i < handler.size(); i++) {
            FluidResource res = handler.getResource(i);
            if (!res.isEmpty() && res.is(FluidTags.WATER) && handler.getAmountAsLong(i) > 0) {
                return true;
            }
        }
        return false;
    }

    private void processEnergyInputSlot() {
        ItemStack stack = this.inventory.getItem(ENERGY_INPUT_SLOT);
        int currentEnergy = this.energyStorage.getAmountAsInt();
        int space = ENERGY_CAPACITY - currentEnergy;
        if (stack.isEmpty() || space <= 0) return;

        ItemAccess slotAccess = ItemAccess.forHandlerIndex(
                VanillaContainerWrapper.of(this.inventory), ENERGY_INPUT_SLOT
        );
        EnergyHandler itemEnergy = slotAccess.getCapability(Capabilities.Energy.ITEM);
        if (itemEnergy == null) return;

        int toExtract = Math.min(space, MAX_ENERGY_RECEIVE);
        if (toExtract <= 0) return;

        int canExtract;
        try (Transaction sim = Transaction.openRoot()) {
            canExtract = itemEnergy.extract(toExtract, sim);
        }

        if (canExtract > 0) {
            try (Transaction tx = Transaction.openRoot()) {
                int extracted = itemEnergy.extract(canExtract, tx);
                if (extracted > 0) {
                    tx.commit();
                    this.energyStorage.set(currentEnergy + extracted);
                    this.setChanged();
                }
            }
        }
    }

    public static boolean hasExtractableEnergy(ItemStack stack) {
        if (stack.isEmpty()) return false;
        SimpleContainer temp = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(temp), 0);
        EnergyHandler handler = access.getCapability(Capabilities.Energy.ITEM);
        if (handler == null) return false;

        try (Transaction sim = Transaction.openRoot()) {
            return handler.extract(1, sim) > 0;
        }
    }

    private void chargeGasItemInSlot() {
        ItemStack stack = this.inventory.getItem(GAS_CHARGE_SLOT);
        int currentGas = this.gasStorage.getAmountAsInt(0);
        if (stack.isEmpty() || currentGas <= 0) return;

        ItemAccess slotAccess = ItemAccess.forHandlerIndex(
                VanillaContainerWrapper.of(this.inventory), GAS_CHARGE_SLOT
        );
        ResourceHandler<FluidResource> itemFluid = slotAccess.getCapability(Capabilities.Fluid.ITEM);
        if (itemFluid == null) return;

        int available = Math.min(currentGas, MAX_GAS_CHARGE_RATE);
        if (available <= 0) return;

        FluidResource oxygenResource = FluidResource.of(ModFluids.OXYGEN.get());
        int accepted;
        try (Transaction sim = Transaction.openRoot()) {
            accepted = itemFluid.insert(oxygenResource, available, sim);
        }

        if (accepted > 0) {
            try (Transaction tx = Transaction.openRoot()) {
                int extracted = this.gasStorage.extract(0, oxygenResource, accepted, tx);
                int inserted = itemFluid.insert(oxygenResource, extracted, tx);
                if (extracted > 0 && inserted == extracted) {
                    tx.commit();
                    this.setChanged();
                }
            }
        }
    }

    //#endregion

    //#region WorldlyContainer
    @Override
    public int[] getSlotsForFace(Direction side) {
        return NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return this.inventory.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.inventory.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return this.inventory.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return this.inventory.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.inventory.setItem(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.inventory.clearContent();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);

        int energy = this.energyStorage.getAmountAsInt();
        if (energy > 0) {
            components.set(ModDataComponents.STORED_ENERGY.get(), energy);
        }

        FluidResource waterRes = this.waterStorage.getResource(0);
        int waterAmount = this.waterStorage.getAmountAsInt(0);
        if (!waterRes.isEmpty() && waterAmount > 0) {
            components.set(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.copyOf(new FluidStack(waterRes.getFluid(), waterAmount)));
        }

        FluidResource gasRes = this.gasStorage.getResource(0);
        int gasAmount = this.gasStorage.getAmountAsInt(0);
        if (!gasRes.isEmpty() && gasAmount > 0) {
            components.set(ModDataComponents.STORED_GAS.get(), SimpleFluidContent.copyOf(new FluidStack(gasRes.getFluid(), gasAmount)));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);

        Integer storedEnergy = componentInput.get(ModDataComponents.STORED_ENERGY.get());
        if (storedEnergy != null && storedEnergy > 0) {
            this.energyStorage.set(Math.min(storedEnergy, ENERGY_CAPACITY));
        }

        SimpleFluidContent waterContent = componentInput.get(ModDataComponents.STORED_FLUID.get());
        if (waterContent != null && !waterContent.isEmpty()) {
            FluidStack stack = waterContent.copy();
            if (stack.getFluid() == Fluids.WATER) {
                this.waterStorage.set(0, FluidResource.of(stack.getFluid()), Math.min(stack.getAmount(), WATER_CAPACITY));
            }
        }

        SimpleFluidContent gasContent = componentInput.get(ModDataComponents.STORED_GAS.get());
        if (gasContent != null && !gasContent.isEmpty()) {
            FluidStack stack = gasContent.copy();
            if (stack.getFluid() == ModFluids.OXYGEN.get()) {
                this.gasStorage.set(0, FluidResource.of(stack.getFluid()), Math.min(stack.getAmount(), GAS_CAPACITY));
            }
        }
    }
    //#endregion

    //#region Menu, Save, Load and Client Sync
    @Override
    public Component getDisplayName() {
        return Component.translatable("container." + Diving.MODID + ".mini_oxygenator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MiniOxygenatorMenu(containerId, playerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.inventory.getItems());

        output.putInt("Energy", this.energyStorage.getAmountAsInt());
        output.putBoolean("HasWaterBelow", this.hasWaterBelow);

        FluidResource waterRes = this.waterStorage.getResource(0);
        int waterAmount = this.waterStorage.getAmountAsInt(0);
        if (!waterRes.isEmpty() && waterAmount > 0) {
            Identifier fluidId = BuiltInRegistries.FLUID.getKey(waterRes.getFluid());
            output.putString("WaterId", fluidId.toString());
            output.putInt("WaterAmount", waterAmount);
        }

        FluidResource gasRes = this.gasStorage.getResource(0);
        int gasAmount = this.gasStorage.getAmountAsInt(0);
        if (!gasRes.isEmpty() && gasAmount > 0) {
            Identifier gasId = BuiltInRegistries.FLUID.getKey(gasRes.getFluid());
            output.putString("GasId", gasId.toString());
            output.putInt("GasAmount", gasAmount);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.inventory.getItems());

        int energy = input.getIntOr("Energy", 0);
        this.energyStorage.set(Math.max(0, Math.min(energy, ENERGY_CAPACITY)));
        this.hasWaterBelow = input.getBooleanOr("HasWaterBelow", false);

        String waterIdStr = input.getStringOr("WaterId", "");
        int waterAmount = input.getIntOr("WaterAmount", 0);
        if (!waterIdStr.isEmpty() && waterAmount > 0) {
            Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(waterIdStr));
            if (fluid == Fluids.WATER) {
                this.waterStorage.set(0, FluidResource.of(fluid), Math.min(waterAmount, WATER_CAPACITY));
            }
        } else {
            this.waterStorage.set(0, FluidResource.EMPTY, 0);
        }

        String gasIdStr = input.getStringOr("GasId", "");
        int gasAmount = input.getIntOr("GasAmount", 0);
        if (!gasIdStr.isEmpty() && gasAmount > 0) {
            Fluid gas = BuiltInRegistries.FLUID.getValue(Identifier.parse(gasIdStr));
            if (gas == ModFluids.OXYGEN.get()) {
                this.gasStorage.set(0, FluidResource.of(gas), Math.min(gasAmount, GAS_CAPACITY));
            }
        } else {
            this.gasStorage.set(0, FluidResource.EMPTY, 0);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && !this.level.isClientSide()) {
            Containers.dropContents(this.level, pos, this.inventory);
        }
        super.preRemoveSideEffects(pos, state);
    }
    //#endregion
}
