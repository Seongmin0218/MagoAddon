package com.seongmin0218.magoaddon.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.ArrayList;
import java.util.List;

public final class MintGrowth {

    // ==================================================
    // Extra Delight 민트
    // ==================================================

    private static final String MINT_CROP =
            "extradelight:mint_crop";

    // 질소비료의 전체 적용 범위: 9x9
    private static final int GROWTH_RADIUS =
            NitrogenFertilizerItem.GROWTH_RADIUS;

    // 민트 한 포기의 확산 범위: 5x5
    private static final int SPREAD_RADIUS = 2;

    private MintGrowth() {
    }

    // ==================================================
    // 지원 블록 확인
    // ==================================================

    public static boolean isSupportedMint(
            BlockState state
    ) {

        String id = BuiltInRegistries.BLOCK
                .getKey(state.getBlock())
                .toString();

        return id.equals(MINT_CROP);
    }

    // ==================================================
    // 질소비료 적용
    // ==================================================

    public static InteractionResult growMint(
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

        BlockPos center = context.getClickedPos();

        BlockState clickedState =
                level.getBlockState(center);

        if (!isSupportedMint(clickedState)) {
            return InteractionResult.PASS;
        }

        // 클라이언트에서는 상호작용 결과만 반환.
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.FAIL;
        }

        // 클릭한 위치의 수정 권한 확인.
        if (!FertilizerInteractionEvents.canAffect(
                serverLevel,
                center,
                context
        )) {

            return InteractionResult.FAIL;
        }

        // ==============================================
        // 기존 민트 목록 수집
        // ==============================================

        List<BlockPos> originalMints =
                new ArrayList<>();

        for (int dx = -GROWTH_RADIUS;
             dx <= GROWTH_RADIUS;
             dx++) {

            for (int dz = -GROWTH_RADIUS;
                 dz <= GROWTH_RADIUS;
                 dz++) {

                BlockPos target =
                        center.offset(dx, 0, dz);

                if (!serverLevel.hasChunkAt(target)
                        || serverLevel.isOutsideBuildHeight(target)) {

                    continue;
                }

                BlockState targetState =
                        serverLevel.getBlockState(target);

                if (!isSupportedMint(targetState)) {
                    continue;
                }

                if (!FertilizerInteractionEvents.canAffect(
                        serverLevel,
                        target,
                        context
                )) {

                    continue;
                }

                originalMints.add(target);
            }
        }

        // ==============================================
        // 기존 민트마다 한 번씩 확산
        // ==============================================
        //
        // 확산 전에 기존 민트 목록을 먼저 수집하여
        // 신규 민트의 연쇄 확산을 방지한다.
        // ==============================================

        int grownCount = 0;

        for (BlockPos source : originalMints) {

            if (spreadMint(
                    serverLevel,
                    center,
                    source,
                    context
            )) {

                grownCount++;
            }
        }

        // 확산 성공 대상이 없다면 비료를 소비하지 않는다.
        if (grownCount == 0) {
            return InteractionResult.FAIL;
        }

        // 크리에이티브 모드에서는 비료 미소비.
        if (!player.getAbilities().instabuild) {

            context.getItemInHand().shrink(1);
        }

        return InteractionResult.CONSUME;
    }

    // ==================================================
    // 민트 한 포기의 확산
    // ==================================================

    private static boolean spreadMint(
            ServerLevel level,
            BlockPos center,
            BlockPos source,
            UseOnContext context
    ) {

        BlockState sourceState =
                level.getBlockState(source);

        if (!isSupportedMint(sourceState)) {
            return false;
        }

        // 원본 ED의 추운 바이옴 확산 제한 유지.
        if (level.getBiome(source)
                .is(Tags.Biomes.IS_COLD)) {

            return false;
        }

        // 원본 민트의 생존 조건 확인.
        if (!sourceState.canSurvive(level, source)) {

            return false;
        }

        List<BlockPos> candidates =
                new ArrayList<>();

        // ==============================================
        // 확산 가능한 주변 공간 탐색
        // ==============================================

        for (int dx = -SPREAD_RADIUS;
             dx <= SPREAD_RADIUS;
             dx++) {

            for (int dz = -SPREAD_RADIUS;
                 dz <= SPREAD_RADIUS;
                 dz++) {

                if (dx == 0 && dz == 0) {
                    continue;
                }

                BlockPos target =
                        source.offset(dx, 0, dz);

                if (canSpreadTo(
                        level,
                        center,
                        target,
                        sourceState,
                        context
                )) {

                    candidates.add(target);
                }
            }
        }

        if (candidates.isEmpty()) {
            return false;
        }

        // 확산 가능한 위치 중 하나를 무작위 선택.
        int index = level.getRandom()
                .nextInt(candidates.size());

        BlockPos target = candidates.get(index);

        // 실제 블록 설치 직전 조건 재확인.
        if (!canSpreadTo(
                level,
                center,
                target,
                sourceState,
                context
        )) {

            return false;
        }

        // ==============================================
        // 새로운 민트 생성
        // ==============================================

        boolean success = level.setBlock(
                target,
                sourceState,
                Block.UPDATE_ALL
        );

        if (!success) {
            return false;
        }

        // 기존 질소비료와 동일한 성장 파티클.
        level.levelEvent(
                1505,
                target,
                0
        );

        return true;
    }

    // ==================================================
    // 확산 위치 검증
    // ==================================================

    private static boolean canSpreadTo(
            ServerLevel level,
            BlockPos center,
            BlockPos target,
            BlockState mintState,
            UseOnContext context
    ) {

        // 비료의 전체 9x9 범위를 벗어나지 않는다.
        if (Math.abs(target.getX() - center.getX())
                > GROWTH_RADIUS

                || Math.abs(target.getZ() - center.getZ())
                > GROWTH_RADIUS

                || target.getY() != center.getY()) {

            return false;
        }

        // 주변 청크 강제 로딩 방지.
        if (!level.hasChunkAt(target)
                || level.isOutsideBuildHeight(target)) {

            return false;
        }

        // 다른 작물 및 블록을 덮어쓰지 않는다.
        if (!level.getBlockState(target).isAir()) {

            return false;
        }

        // 바닐라 및 FTB Chunks 권한 검사.
        if (!FertilizerInteractionEvents.canAffect(
                level,
                target,
                context
        )) {

            return false;
        }

        // ED 원본 민트 블록의 canSurvive 호출.
        //
        // 토양: #minecraft:dirt
        // 밝기: 8 이상
        //
        // 별도 ED 의존성 없이 원본 조건을 사용한다.
        return mintState.canSurvive(
                level,
                target
        );
    }
}