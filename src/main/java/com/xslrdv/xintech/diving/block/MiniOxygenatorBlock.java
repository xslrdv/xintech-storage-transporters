package com.xslrdv.xintech.diving.block;

import com.xslrdv.xintech.diving.block.entity.MiniOxygenatorBlockEntity;
import com.xslrdv.xintech.diving.registry.ModBlockEntities;
import com.xslrdv.xintech.diving.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MiniOxygenatorBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    // Неполнотелый хитбокс (основание-насос + корпус), подгонишь под свою модель Blockbench
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0),
            Block.box(2.0, 4.0, 2.0, 14.0, 14.0, 14.0)
    );

    public MiniOxygenatorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ACTIVE, false)
        );
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(ACTIVE, false);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return this.rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MiniOxygenatorBlockEntity oxyBE) {
            oxyBE.updateWaterSourceFromBelow();
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MiniOxygenatorBlockEntity oxyBE) {
            oxyBE.updateWaterSourceFromBelow();
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MiniOxygenatorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            if (level.getBlockEntity(pos) instanceof MiniOxygenatorBlockEntity oxyBE) {
                serverPlayer.openMenu(oxyBE, pos);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return type == ModBlockEntities.MINI_OXYGENATOR.get()
                ? (lvl, pos, st, be) -> ((MiniOxygenatorBlockEntity) be).tickServer()
                : null;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof MiniOxygenatorBlockEntity oxyBE) {
            int energy = oxyBE.getEnergyStorage().getAmountAsInt();

            FluidResource waterResource = oxyBE.getWaterStorage().getResource(0);
            int waterAmount = oxyBE.getWaterStorage().getAmountAsInt(0);
            SimpleFluidContent waterContent = (!waterResource.isEmpty() && waterAmount > 0)
                    ? SimpleFluidContent.copyOf(new FluidStack(waterResource.getFluid(), waterAmount))
                    : null;

            FluidResource gasResource = oxyBE.getGasStorage().getResource(0);
            int gasAmount = oxyBE.getGasStorage().getAmountAsInt(0);
            SimpleFluidContent gasContent = (!gasResource.isEmpty() && gasAmount > 0)
                    ? SimpleFluidContent.copyOf(new FluidStack(gasResource.getFluid(), gasAmount))
                    : null;

            for (ItemStack drop : drops) {
                if (drop.is(this.asItem())) {
                    if (energy > 0) {
                        drop.set(ModDataComponents.STORED_ENERGY.get(), energy);
                    }
                    if (waterContent != null) {
                        drop.set(ModDataComponents.STORED_FLUID.get(), waterContent);
                    }
                    if (gasContent != null) {
                        drop.set(ModDataComponents.STORED_GAS.get(), gasContent);
                    }
                }
            }
        }
        return drops;
    }
}
