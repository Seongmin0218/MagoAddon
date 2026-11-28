package com.seongmin0218.magoaddon.block;

import com.mojang.serialization.MapCodec;

import com.seongmin0218.magoaddon.blockentity.FertilizerMixerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

import com.seongmin0218.magoaddon.menu.FertilizerMixerMenu;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

import com.seongmin0218.magoaddon.registry.MagoBlockEntities;

import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class FertilizerMixerBlock
        extends Block
        implements EntityBlock {

    public static final MapCodec<FertilizerMixerBlock> CODEC =
            simpleCodec(FertilizerMixerBlock::new);

    public static final DirectionProperty FACING =
            BlockStateProperties.HORIZONTAL_FACING;

    public static final BooleanProperty LIT =
            BlockStateProperties.LIT;

    // ==================================================
    // 생성자
    // ==================================================

    public FertilizerMixerBlock(Properties properties) {

        super(properties);

        registerDefaultState(
                stateDefinition.any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(LIT, false)
        );
    }

    @Override
    public MapCodec<FertilizerMixerBlock> codec() {
        return CODEC;
    }

    // ==================================================
    // 블록 방향 및 상태
    // ==================================================

    @Override
    public BlockState getStateForPlacement(
            BlockPlaceContext context
    ) {

        return defaultBlockState()
                .setValue(
                        FACING,
                        context.getHorizontalDirection()
                                .getOpposite()
                )
                .setValue(LIT, false);
    }

    @Override
    public BlockState rotate(
            BlockState state,
            Rotation rotation
    ) {

        return state.setValue(
                FACING,
                rotation.rotate(state.getValue(FACING))
        );
    }

    @Override
    public BlockState mirror(
            BlockState state,
            Mirror mirror
    ) {

        return state.rotate(
                mirror.getRotation(state.getValue(FACING))
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {

        builder.add(FACING, LIT);
    }

    // ==================================================
    // BlockEntity 생성
    // ==================================================

    @Override
    public BlockEntity newBlockEntity(
            BlockPos pos,
            BlockState state
    ) {

        return new FertilizerMixerBlockEntity(pos, state);
    }

    // ==================================================
    // 서버 틱 연결
    // ==================================================

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {

        // 클라이언트에서는 제작 로직을 실행하지 않음.
        if (level.isClientSide) {
            return null;
        }

        // 비료 배합기의 BlockEntity만 처리.
        if (type != MagoBlockEntities.FERTILIZER_MIXER.get()) {
            return null;
        }

        return (tickLevel, pos, tickState, blockEntity) -> {

            if (blockEntity
                    instanceof FertilizerMixerBlockEntity mixer) {

                FertilizerMixerBlockEntity.serverTick(
                        tickLevel,
                        pos,
                        tickState,
                        mixer
                );
            }
        };
    }

    // ==================================================
    // 우클릭 GUI 열기
    // ==================================================

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {

        // GUI 실행 여부는 서버에서 판단.
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.FAIL;
        }

        // 비료 제작술 해금 및 FakePlayer 검사.
        if (!FertilizerMixerBlockEntity.canUse(serverPlayer)) {

            serverPlayer.displayClientMessage(

                    Component.translatable(
                            "message.magoaddon.fertilizer_mixer.locked"
                    ),

                    true
            );

            return InteractionResult.CONSUME;
        }

        if (!(level.getBlockEntity(pos)
                instanceof FertilizerMixerBlockEntity mixer)) {

            return InteractionResult.FAIL;
        }

        serverPlayer.openMenu(

                new SimpleMenuProvider(

                        (containerId, playerInventory, menuPlayer) -> {

                            if (!FertilizerMixerBlockEntity
                                    .canUse(menuPlayer)) {

                                return null;
                            }

                            return new FertilizerMixerMenu(
                                    containerId,
                                    playerInventory,
                                    mixer
                            );
                        },

                        Component.translatable(
                                "container.magoaddon.fertilizer_mixer"
                        )
                )
        );

        return InteractionResult.CONSUME;
    }

    // ==================================================
    // 블록 제거 및 내부 아이템 드롭
    // ==================================================

    @Override
    protected void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean movedByPiston
    ) {

        // 실제로 다른 블록으로 교체되는 경우만 처리.
        // LIT 또는 FACING 변경 시에는 내부 데이터를 유지.
        if (!state.is(newState.getBlock())) {

            if (!level.isClientSide
                    && level.getBlockEntity(pos)
                    instanceof FertilizerMixerBlockEntity mixer) {

                mixer.dropInventory();
            }
        }

        super.onRemove(
                state,
                level,
                pos,
                newState,
                movedByPiston
        );
    }
}