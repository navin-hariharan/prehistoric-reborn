package com.prehistoricreborn.lab;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.prehistoricreborn.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Every machine of the genetics lab: faces the player who placed it, shows its working state in {@link #ACTIVE}
 * (drives the animated parts and the incubator's warm light), and opens its GUI on use.
 */
public class LabMachineBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<LabMachineBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            MachineKind.CODEC.fieldOf("kind").forGetter(b -> b.kind),
            propertiesCodec()
    ).apply(i, LabMachineBlock::new));
    //#endif

    public final MachineKind kind;

    public LabMachineBlock(MachineKind kind, BlockBehaviour.Properties properties) {
        super(properties);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return LabMachineShapes.of(this.kind);      // the machine model's envelope (generated)
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        //#if MC >= 12104
        //$$ return RenderShape.INVISIBLE;                     // drawn by client.lab.LabMachineRenderer (1.21.4 removed ENTITYBLOCK_ANIMATED)
        //#else
        return RenderShape.ENTITYBLOCK_ANIMATED;        // drawn by client.lab.LabMachineRenderer (the machine models)
        //#endif
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LabMachineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.LAB_MACHINE.get(),
                (l, p, s, be) -> be.serverTick());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof LabMachineBlockEntity be) {
            com.prehistoricreborn.platform.Services.PLATFORM.openMenu(sp, be, buf -> {
                buf.writeBlockPos(pos);
                buf.writeVarInt(this.kind.ordinal());
            });
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    //#if MC < 12105
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof LabMachineBlockEntity be) {
            be.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //#endif

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    //#if MC >= 12109
    //$$ public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction from) {
    //#else
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
    //#endif
        return level.getBlockEntity(pos) instanceof LabMachineBlockEntity be ? be.comparatorSignal() : 0;
    }
}
