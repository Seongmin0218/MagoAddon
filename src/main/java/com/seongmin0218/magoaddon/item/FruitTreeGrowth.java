package com.seongmin0218.magoaddon.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.Set;

public final class FruitTreeGrowth {

    // ==================================================
    // 농산물 통합 기준 대표 과수 묘목
    // ==================================================

    private static final Set<String> SUPPORTED_SAPLINGS =
            Set.of(
                    // Fruits Delight
                    "fruitsdelight:apple_sapling",
                    "fruitsdelight:orange_sapling",
                    "fruitsdelight:bayberry_sapling",
                    "fruitsdelight:fig_sapling",
                    "fruitsdelight:hawberry_sapling",
                    "fruitsdelight:kiwi_sapling",
                    "fruitsdelight:lychee_sapling",
                    "fruitsdelight:mango_sapling",
                    "fruitsdelight:mangosteen_sapling",
                    "fruitsdelight:peach_sapling",
                    "fruitsdelight:pear_sapling",
                    "fruitsdelight:persimmon_sapling",
                    "fruitsdelight:durian_sapling",

                    // Extra Delight
                    "extradelight:lemon_sapling",
                    "extradelight:grapefruit_sapling",
                    "extradelight:lime_sapling",
                    "extradelight:hazelnut_sapling"
            );

    // ==================================================
    // 대형 과수
    // ==================================================

    private static final Set<String> LARGE_TREE_SAPLINGS =
            Set.of(
                    "fruitsdelight:durian_sapling",
                    "fruitsdelight:mangosteen_sapling",
                    "fruitsdelight:persimmon_sapling"
            );

    // 나무 생성 전 보호구역 검사 여유 범위.
    private static final int NORMAL_TREE_RADIUS = 4;
    private static final int NORMAL_TREE_HEIGHT = 12;

    private static final int LARGE_TREE_RADIUS = 12;
    private static final int LARGE_TREE_HEIGHT = 28;

    private FruitTreeGrowth() {
    }

    // ==================================================
    // 지원 묘목 확인
    // ==================================================

    public static boolean isSupportedSapling(
            BlockState state
    ) {
        if (!(state.getBlock() instanceof SaplingBlock)) {
            return false;
        }

        return SUPPORTED_SAPLINGS.contains(
                getBlockId(state)
        );
    }

    // ==================================================
    // 질소비료 사용
    // ==================================================

    public static InteractionResult growSapling(
            UseOnContext context
    ) {
        Level level = context.getLevel();
        Player player = context.getPlayer();

        if (player == null
                || player.isSpectator()
                || player instanceof FakePlayer
                || !player.getAbilities().mayBuild) {

            return InteractionResult.FAIL;
        }

        BlockPos pos = context.getClickedPos();

        BlockState initialState =
                level.getBlockState(pos);

        if (!isSupportedSapling(initialState)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.FAIL;
        }

        // 나무 생성 범위의 보호구역 검사.
        if (!canGrowTree(
                serverLevel,
                pos,
                initialState,
                context
        )) {
            return InteractionResult.FAIL;
        }

        // 토양 등 기존 묘목 생존 조건 유지.
        if (!initialState.canSurvive(serverLevel, pos)) {
            return InteractionResult.FAIL;
        }

        // ----------------------------------------------
        // 바닐라 SaplingBlock 성장 함수 사용
        // ----------------------------------------------

        /*
         * 일반 SaplingBlock의 성장 과정:
         *
         * stage=0 -> stage=1 -> 나무 생성
         *
         * 성장 함수는 최대 두 번만 호출한다.
         * 모드의 원본 TreeGrower 및 ConfiguredFeature를
         * 이용하므로 나무 형태를 별도로 구현하지 않는다.
         */

        for (int attempt = 0; attempt < 2; attempt++) {

            BlockState currentState =
                    serverLevel.getBlockState(pos);

            if (!currentState.is(
                    initialState.getBlock()
            )) {
                break;
            }

            if (!(currentState.getBlock()
                    instanceof SaplingBlock sapling)) {

                break;
            }

            sapling.performBonemeal(
                    serverLevel,
                    serverLevel.getRandom(),
                    pos,
                    currentState
            );

            // 나무 생성이 완료되면 즉시 종료.
            if (!serverLevel.getBlockState(pos)
                    .is(initialState.getBlock())) {

                break;
            }
        }

        // ----------------------------------------------
        // 실제 성장 성공 여부 검사
        // ----------------------------------------------

        BlockState finalState =
                serverLevel.getBlockState(pos);

        boolean grown =
                finalState.is(BlockTags.LOGS);

        if (!grown) {

            /*
             * 공간 부족 등으로 나무 생성에 실패하고
             * 묘목의 stage만 변경된 경우 원상복구.
             */

            if (finalState.is(initialState.getBlock())
                    && finalState != initialState) {

                serverLevel.setBlock(
                        pos,
                        initialState,
                        Block.UPDATE_CLIENTS
                );
            }

            return InteractionResult.FAIL;
        }

        // ----------------------------------------------
        // 성장 성공
        // ----------------------------------------------

        serverLevel.levelEvent(
                1505,
                pos,
                0
        );

        if (!player.getAbilities().instabuild) {

            context.getItemInHand().shrink(1);
        }

        return InteractionResult.CONSUME;
    }

    // ==================================================
    // 나무 생성 전 보호구역 검사
    // ==================================================

    private static boolean canGrowTree(
            ServerLevel level,
            BlockPos pos,
            BlockState state,
            UseOnContext context
    ) {

        String id = getBlockId(state);

        boolean largeTree =
                LARGE_TREE_SAPLINGS.contains(id);

        int radius = largeTree
                ? LARGE_TREE_RADIUS
                : NORMAL_TREE_RADIUS;

        int height = largeTree
                ? LARGE_TREE_HEIGHT
                : NORMAL_TREE_HEIGHT;

        // 월드 높이 제한 확인.
        if (level.isOutsideBuildHeight(pos.below())
                || level.isOutsideBuildHeight(
                        pos.above(height)
                )) {

            return false;
        }

        // 묘목 아래 토양 변경 가능 여부.
        if (!FertilizerInteractionEvents.canAffect(
                level,
                pos.below(),
                context
        )) {
            return false;
        }

        /*
         * FTB Chunks 및 바닐라 보호구역은
         * 수평 좌표 기준으로 검사한다.
         *
         * 나무의 예상 생성 범위와 여유 공간까지
         * 보수적으로 확인한다.
         *
         * 주변 청크를 강제로 로드하지 않는다.
         */

        for (int dx = -radius; dx <= radius; dx++) {

            for (int dz = -radius; dz <= radius; dz++) {

                BlockPos target =
                        pos.offset(dx, 0, dz);

                if (!FertilizerInteractionEvents.canAffect(
                        level,
                        target,
                        context
                )) {

                    return false;
                }
            }
        }

        return true;
    }

    // ==================================================
    // 레지스트리 ID
    // ==================================================

    private static String getBlockId(
            BlockState state
    ) {

        return BuiltInRegistries.BLOCK
                .getKey(state.getBlock())
                .toString();
    }
}