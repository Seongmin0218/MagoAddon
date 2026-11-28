package com.seongmin0218.magoaddon.item;

import com.seongmin0218.magoaddon.MagoAddon;

import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.api.Protection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = MagoAddon.MOD_ID)
public final class FertilizerInteractionEvents {

    private static final String CORN_BOTTOM =
            "extradelight:corn_bottom";

    private static final String CORN_TOP =
            "extradelight:corn_top";

    private FertilizerInteractionEvents() {
    }

    // ==================================================
    // 비료 우선 사용
    // ==================================================

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(
            PlayerInteractEvent.RightClickBlock event
    ) {

        if (event.isCanceled()) {
            return;
        }

        Player player = event.getEntity();

        ItemStack stack = event.getItemStack();

        BlockState state =
                event.getLevel().getBlockState(
                        event.getPos()
                );

        String blockId = BuiltInRegistries.BLOCK
                .getKey(state.getBlock())
                .toString();

        boolean nitrogenFertilizer =
                stack.getItem()
                        instanceof NitrogenFertilizerItem;

        boolean corn =
                blockId.equals(CORN_BOTTOM)
                        || blockId.equals(CORN_TOP);

        boolean cornBoneMeal =
                corn && stack.is(Items.BONE_MEAL);

        // 질소비료 또는 옥수수에 사용하는 뼛가루만 처리.
        if (!nitrogenFertilizer && !cornBoneMeal) {
            return;
        }

        if (player.isSpectator()) {
            return;
        }

        if (player instanceof FakePlayer
                || event.getUseItem() == TriState.FALSE
                || event.getUseBlock() == TriState.FALSE) {

            cancel(event, InteractionResult.FAIL);

            return;
        }

        UseOnContext context = new UseOnContext(
                player,
                event.getHand(),
                event.getHitVec()
        );

        // ----------------------------------------------
        // 질소비료
        // ----------------------------------------------

        if (stack.getItem()
                instanceof NitrogenFertilizerItem fertilizer) {

            InteractionResult result =
                    fertilizer.onItemUseFirst(
                            stack,
                            context
                    );

            // 지원하지 않는 블록은 원래 동작 유지.
            if (result == InteractionResult.PASS) {
                return;
            }

            // 수확 이벤트가 다시 실행되지 않도록 차단.
            cancel(event, result);

            return;
        }

        // ----------------------------------------------
        // 옥수수 뼛가루
        // ----------------------------------------------

        if (event.getLevel() instanceof ServerLevel level) {

            BlockPos base = blockId.equals(CORN_TOP)
                    ? event.getPos().below()
                    : event.getPos();

            BlockPos upper = base.above();

            // 상하단 모두 수정 권한 확인.
            if (!canAffect(level, base, context)
                    || !canAffect(level, upper, context)) {

                cancel(event, InteractionResult.FAIL);

                return;
            }
        }

        int originalCount = stack.getCount();

        // 기존 Extra Delight의 뼛가루 성장 함수 실행.
        InteractionResult result =
                Items.BONE_MEAL.useOn(context);

        // Creative 모드에서 소비하지 않도록 유지.
        if (player.getAbilities().instabuild) {
            stack.setCount(originalCount);
        }

        // 이미 성숙하여 뼛가루가 작동하지 않아도
        // 일반 우클릭 수확으로 넘어가지 않게 한다.
        if (result == InteractionResult.PASS) {
            result = InteractionResult.FAIL;
        }

        cancel(event, result);
    }

    // ==================================================
    // 이벤트 종료
    // ==================================================

    private static void cancel(
            PlayerInteractEvent.RightClickBlock event,
            InteractionResult result
    ) {

        event.setCanceled(true);
        event.setCancellationResult(result);
    }

    // ==================================================
    // 실제 권한 검사
    // ==================================================

    public static boolean canAffect(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {

        Player player = context.getPlayer();

        if (player == null
                || player instanceof FakePlayer
                || player.isSpectator()
                || !player.getAbilities().mayBuild
                || !level.hasChunkAt(pos)
                || level.isOutsideBuildHeight(pos)
                || !level.getWorldBorder().isWithinBounds(pos)) {

            return false;
        }

        Direction face =
                pos.equals(context.getClickedPos())
                        ? context.getClickedFace()
                        : Direction.UP;

        if (!level.mayInteract(player, pos)
                || !player.mayUseItemAt(
                        pos,
                        face,
                        context.getItemInHand()
                )) {

            return false;
        }

        // FTB Chunks가 설치된 경우 실제 API 사용.
        if (ModList.get().isLoaded("ftbchunks")) {

            return FTBProtection.canAffect(
                    player,
                    pos,
                    context
            );
        }

        return true;
    }

    // ==================================================
    // 선택적 FTB Chunks 연동
    // ==================================================

    private static final class FTBProtection {

        private static boolean canAffect(
                Player player,
                BlockPos pos,
                UseOnContext context
        ) {

            var api = FTBChunksAPI.api();

            if (!api.isManagerLoaded()) {
                return false;
            }

            var manager = api.getManager();

            // 상호작용 권한.
            if (manager.shouldPreventInteraction(
                    player,
                    context.getHand(),
                    pos,
                    Protection.INTERACT_BLOCK,
                    null
            )) {

                return false;
            }

            // 블록 수정 권한.
            if (manager.shouldPreventInteraction(
                    player,
                    context.getHand(),
                    pos,
                    Protection.EDIT_BLOCK,
                    null
            )) {

                return false;
            }

            return true;
        }
    }
}