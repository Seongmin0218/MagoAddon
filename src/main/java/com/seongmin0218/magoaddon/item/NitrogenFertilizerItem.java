package com.seongmin0218.magoaddon.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NitrogenFertilizerItem extends Item {

    public static final int GROWTH_RADIUS = 4;

    private static final int FRUIT_VERTICAL_RADIUS = 4;
    private static final int MAX_GROWTH_ATTEMPTS = 16;

    // ==================================================
    // Mago 농부 작물 태그
    // ==================================================

    private static final TagKey<Block> FIELD_CROPS =
            createTag("mago_skill", "farm_crop_field");

    private static final TagKey<Block> FRUIT_CROPS =
            createTag("mago_skill", "farm_crop_fruit");

    private static final TagKey<Block> GRAPE_CROPS =
            createTag("mago_skill", "farm_grape_crop");

    // ==================================================
    // 농산물 통합에서 제외된 중복 작물
    // ==================================================

    private static final Set<String> EXCLUDED_CROPS =
            Set.of(
                    "kaleidoscope_cookery:tomato_crop",
                    "kaleidoscope_cookery:rice_crop",
                    "kaleidoscope_cookery:tea_tree",

                    "culturaldelights:corn",
                    "culturaldelights:corn_upper",

                    "extradelight:cucumber_crop",
                    "extradelight:chili_crop",
                    "extradelight:coffee_bush",
                    "extradelight:apple_leaves",
                    "extradelight:orange_leaves",

                    "fruitsdelight:blueberry_bush",
                    "fruitsdelight:lemon_tree",
                    "fruitsdelight:lemon_leaves"
            );

    // ==================================================
    // 일반 특수 작물
    // ==================================================

    private static final Set<String> SPECIAL_AGE_CROPS =
            Set.of(
                    "minecraft:sweet_berry_bush",
                    "minecraft:nether_wart",
                    "minecraft:cocoa",

                    "farmersdelight:tomatoes",
                    "farmersdelight:tomatoes_on_rope",
                    "farmersdelight:budding_tomatoes",
                    "farmersdelight:rice_panicles",

                    "extradelight:ginger_crop",
                    "extradelight:garlic_crop",
                    "extradelight:strawberry_crop",
                    "extradelight:peanut_crop",

                    "biomeswevegone:blueberry_bush",

                    "fruitsdelight:cranberry_bush",
                    "fruitsdelight:pineapple"
            );

    private static final Set<String> NATIVE_GROWTH_CROPS =
            Set.of(
                    "minecraft:pitcher_crop",
                    "farmersdelight:rice"
            );

    // ==================================================
    // Extra Delight 옥수수
    // ==================================================

    private static final String CORN_BOTTOM =
            "extradelight:corn_bottom";

    private static final String CORN_TOP =
            "extradelight:corn_top";

    // ==================================================
    // Farmer's Respite 차
    // ==================================================

    private static final String SMALL_TEA_BUSH =
            "farmersrespite:small_tea_bush";

    private static final String TEA_BUSH =
            "farmersrespite:tea_bush";

    // ==================================================
    // Farmer's Respite 커피
    // ==================================================

    private static final String COFFEE_BUSH =
            "farmersrespite:coffee_bush";

    private static final String COFFEE_BUSH_TOP =
            "farmersrespite:coffee_bush_top";

    private static final String COFFEE_STEM =
            "farmersrespite:coffee_stem";

    private static final String COFFEE_MIDDLE =
            "farmersrespite:coffee_stem_middle";

    private static final String COFFEE_DOUBLE =
            "farmersrespite:coffee_stem_double";

    private static final Set<String> COFFEE_BLOCKS =
            Set.of(
                    COFFEE_BUSH,
                    COFFEE_BUSH_TOP,
                    COFFEE_STEM,
                    COFFEE_MIDDLE,
                    COFFEE_DOUBLE
            );

    // ==================================================
    // Kaleidoscope Tavern 포도
    // ==================================================

    private static final Map<String, String> GRAPE_VARIANTS =
            Map.of(
                    "kaleidoscope_tavern:grapevine_trellis",
                    "kaleidoscope_tavern:grape_crop",

                    "kaleidoscope_tavern:gold_grapevine_trellis",
                    "kaleidoscope_tavern:gold_grape_crop",

                    "kaleidoscope_tavern:ice_grapevine_trellis",
                    "kaleidoscope_tavern:ice_grape_crop"
            );

    // ==================================================
    // Fruits Delight 과수 / Extra Delight 레몬
    // ==================================================

    private static final Set<String> FRUIT_LEAVES =
            Set.of(
                    "fruitsdelight:apple_leaves",
                    "fruitsdelight:bayberry_leaves",
                    "fruitsdelight:fig_leaves",
                    "fruitsdelight:hawberry_leaves",
                    "fruitsdelight:kiwi_leaves",
                    "fruitsdelight:lychee_leaves",
                    "fruitsdelight:mango_leaves",
                    "fruitsdelight:mangosteen_leaves",
                    "fruitsdelight:orange_leaves",
                    "fruitsdelight:peach_leaves",
                    "fruitsdelight:pear_leaves",
                    "fruitsdelight:persimmon_leaves",
                    "fruitsdelight:durian_leaves",

                    "extradelight:lemon_leaves",
                    "extradelight:grapefruit_leaves",
                    "extradelight:lime_leaves",
                    "extradelight:hazelnut_leaves"
            );

    public NitrogenFertilizerItem(Properties properties) {
        super(properties);
    }

    // ==================================================
    // 아이템 사용
    // ==================================================

    @Override
    public InteractionResult onItemUseFirst(
            ItemStack stack,
            UseOnContext context
    ) {
        return applyFertilizer(context);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return applyFertilizer(context);
    }

    private InteractionResult applyFertilizer(
            UseOnContext context
    ) {
        Level level = context.getLevel();
        Player player = context.getPlayer();

        if (player == null || player.isSpectator()) {
            return InteractionResult.PASS;
        }

        if (player instanceof FakePlayer) {
            return InteractionResult.FAIL;
        }

        BlockPos clickedPos = context.getClickedPos();
        BlockState clickedState =
                level.getBlockState(clickedPos);

        // ED 민트는 성장 단계가 없는 확산형 식물.
        // 일반 작물 성장과 별도로 처리한다.
        if (MintGrowth.isSupportedMint(clickedState)) {
            return MintGrowth.growMint(context);
        }

        // 과수 묘목은 범위 작물 성장과 별도로 처리.
        if (FruitTreeGrowth.isSupportedSapling(clickedState)) {
            return FruitTreeGrowth.growSapling(context);
        }

        if (!isSupportedCrop(clickedState)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.FAIL;
        }

        if (!canAffect(serverLevel, clickedPos, context)) {
            return InteractionResult.FAIL;
        }

        BlockPos center = normalizeCropPosition(
                serverLevel,
                clickedPos
        );

        boolean fruitMode = isFruitLeaf(clickedState);

        Set<BlockPos> processed = new HashSet<>();

        int grownCount = 0;

        // ==============================================
        // 수평 9x9 범위
        // ==============================================

        for (int dx = -GROWTH_RADIUS;
             dx <= GROWTH_RADIUS;
             dx++) {

            for (int dz = -GROWTH_RADIUS;
                 dz <= GROWTH_RADIUS;
                 dz++) {

                int minY = fruitMode
                        ? -FRUIT_VERTICAL_RADIUS : 0;

                int maxY = fruitMode
                        ? FRUIT_VERTICAL_RADIUS : 0;

                for (int dy = minY; dy <= maxY; dy++) {

                    BlockPos target =
                            center.offset(dx, dy, dz);

                    if (!serverLevel.hasChunkAt(target)
                            || serverLevel.isOutsideBuildHeight(target)) {
                        continue;
                    }

                    BlockState targetState =
                            serverLevel.getBlockState(target);

                    if (fruitMode && !isFruitLeaf(targetState)) {
                        continue;
                    }

                    if (!isSupportedCrop(targetState)) {
                        continue;
                    }

                    BlockPos normalized =
                            normalizeCropPosition(
                                    serverLevel,
                                    target
                            );

                    // 다중 블록 작물 중복 처리 방지.
                    if (!processed.add(normalized)) {
                        continue;
                    }

                    if (growCrop(
                            serverLevel,
                            normalized,
                            context
                    )) {
                        grownCount++;

                        serverLevel.levelEvent(
                                1505,
                                normalized,
                                0
                        );
                    }
                }
            }
        }

        // 실제로 성장한 대상이 없으면 미소비.
        if (grownCount == 0) {
            return InteractionResult.FAIL;
        }

        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }

        return InteractionResult.CONSUME;
    }

    // ==================================================
    // 지원 작물 판별
    // ==================================================

    private static boolean isSupportedCrop(
            BlockState state
    ) {
        String id = getBlockId(state);

        if (EXCLUDED_CROPS.contains(id)) {
            return false;
        }

        if (isFruitLeaf(state)
                || COFFEE_BLOCKS.contains(id)
                || GRAPE_VARIANTS.containsKey(id)
                || isGrapeCrop(state)) {
            return true;
        }

        if (id.equals(CORN_BOTTOM)
                || id.equals(CORN_TOP)
                || id.equals(SMALL_TEA_BUSH)
                || id.equals(TEA_BUSH)) {
            return true;
        }

        if (SPECIAL_AGE_CROPS.contains(id)
                || NATIVE_GROWTH_CROPS.contains(id)) {
            return true;
        }

        if (state.is(FIELD_CROPS)) {
            return true;
        }

        if (state.getBlock() instanceof CropBlock
                || state.getBlock() instanceof StemBlock) {
            return true;
        }

        return state.is(Blocks.CAVE_VINES)
                || state.is(Blocks.CAVE_VINES_PLANT)
                || state.is(Blocks.SUGAR_CANE)
                || state.is(Blocks.CACTUS);
    }

    private static boolean isFruitLeaf(BlockState state) {

        String id = getBlockId(state);

        if (EXCLUDED_CROPS.contains(id)) {
            return false;
        }

        if (FRUIT_LEAVES.contains(id)) {
            return true;
        }

        return id.startsWith("fruitsdelight:")
                && state.is(FRUIT_CROPS)
                && id.endsWith("_leaves");
    }

    private static boolean isGrapeCrop(BlockState state) {

        return GRAPE_VARIANTS.containsValue(getBlockId(state))
                || state.is(GRAPE_CROPS);
    }

    // ==================================================
    // 다중 블록 작물의 기준 위치
    // ==================================================

    private static BlockPos normalizeCropPosition(
            Level level,
            BlockPos pos
    ) {
        BlockState state = level.getBlockState(pos);
        String id = getBlockId(state);

        // 옥수수 상단 -> 하단.
        if (id.equals(CORN_TOP)
                && getBlockId(level.getBlockState(pos.below()))
                        .equals(CORN_BOTTOM)) {

            return pos.below();
        }

        // FD 벼의 상단 -> 하단.
        if (id.equals("farmersdelight:rice_panicles")
                && getBlockId(level.getBlockState(pos.below()))
                        .equals("farmersdelight:rice")) {

            return pos.below();
        }

        // 커피는 연결된 줄기 중 최하단을 기준으로 함.
        if (COFFEE_BLOCKS.contains(id)) {

            BlockPos base = pos;

            for (int i = 0; i < 4; i++) {

                BlockPos below = base.below();

                if (level.isOutsideBuildHeight(below)
                        || !COFFEE_BLOCKS.contains(
                                getBlockId(level.getBlockState(below))
                        )) {
                    break;
                }

                base = below;
            }

            return base;
        }

        // 포도 열매 -> 대응하는 지지대.
        if (isGrapeCrop(state)) {

            BlockPos above = pos.above();

            String trellisId =
                    getBlockId(level.getBlockState(above));

            if (id.equals(GRAPE_VARIANTS.get(trellisId))) {
                return above;
            }
        }

        // 차, 벌레잡이풀 등 상하단 작물.
        if (getNamedProperty(state, "half").equals("upper")
                && level.getBlockState(pos.below())
                        .is(state.getBlock())) {

            return pos.below();
        }

        // 사탕수수, 선인장.
        if (state.is(Blocks.SUGAR_CANE)
                || state.is(Blocks.CACTUS)) {

            BlockPos base = pos;

            while (base.getY() > level.getMinBuildHeight()
                    && level.getBlockState(base.below())
                            .is(state.getBlock())) {

                base = base.below();
            }

            return base;
        }

        return pos;
    }

    // ==================================================
    // 성장 유형 분기
    // ==================================================

    private static boolean growCrop(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        BlockState state = level.getBlockState(pos);
        String id = getBlockId(state);

        if (!isSupportedCrop(state)) {
            return false;
        }

        // 옥수수.
        if (id.equals(CORN_BOTTOM)
                || id.equals(CORN_TOP)) {

            return growCorn(level, pos, context);
        }

        // 커피.
        if (COFFEE_BLOCKS.contains(id)) {
            return growCoffee(level, pos, context);
        }

        // 차.
        if (id.equals(SMALL_TEA_BUSH)
                || id.equals(TEA_BUSH)) {

            return growTea(level, pos, context);
        }

        // 포도 지지대 및 결실.
        if (GRAPE_VARIANTS.containsKey(id)) {
            return growGrapevine(level, pos, context);
        }

        // 다른 포도 품종의 기존 열매.
        if (isGrapeCrop(state)) {

            return applyState(
                    level,
                    pos,
                    state,
                    withNamedProperty(state, "age", "5"),
                    context
            );
        }

        // 과수류.
        if (isFruitLeaf(state)) {
            return growFruitLeaves(level, pos, context);
        }

        // 사탕수수, 선인장.
        if (state.is(Blocks.SUGAR_CANE)
                || state.is(Blocks.CACTUS)) {

            return growColumn(
                    level,
                    pos,
                    state.getBlock(),
                    3,
                    context
            );
        }

        // 벼, 벌레잡이풀.
        if (NATIVE_GROWTH_CROPS.contains(id)) {
            return growNativeCrop(level, pos, context);
        }

        // 발광 열매.
        if (state.is(Blocks.CAVE_VINES)
                || state.is(Blocks.CAVE_VINES_PLANT)) {

            return applyState(
                    level,
                    pos,
                    state,
                    withNamedProperty(state, "berries", "true"),
                    context
            );
        }

        // 바닐라 CropBlock.
        if (state.getBlock() instanceof CropBlock crop
                && id.startsWith("minecraft:")) {

            if (crop.isMaxAge(state)) {
                return false;
            }

            return applyState(
                    level,
                    pos,
                    state,
                    crop.getStateForAge(crop.getMaxAge()),
                    context
            );
        }

        // 일반 밭작물, 베리류 등.
        return applyState(
                level,
                pos,
                state,
                getMaxAgeState(state),
                context
        );
    }

    // ==================================================
    // Extra Delight 옥수수 성장
    // ==================================================

    private static boolean growCorn(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        BlockPos base = normalizeCropPosition(level, pos);
        BlockPos upper = base.above();

        BlockState bottomState = level.getBlockState(base);
        BlockState upperState = level.getBlockState(upper);

        if (!getBlockId(bottomState).equals(CORN_BOTTOM)) {
            return false;
        }

        // 옥수수 미로 차원의 특수 작물 제외.
        if (getNamedProperty(bottomState, "dimension")
                .equals("true")) {
            return false;
        }

        boolean hasTop =
                getBlockId(upperState).equals(CORN_TOP);

        if (hasTop
                && getNamedProperty(upperState, "dimension")
                        .equals("true")) {
            return false;
        }

        if (!hasTop && !upperState.isAir()) {
            return false;
        }

        if (!canAffect(level, base, context)
                || !canAffect(level, upper, context)) {
            return false;
        }

        boolean changed = false;

        // 하단 age=3.
        changed |= applyState(
                level,
                base,
                bottomState,
                withNamedProperty(bottomState, "age", "3"),
                context
        );

        upperState = level.getBlockState(upper);

        // 상단이 없는 경우 정상적인 빈 공간에 생성.
        if (upperState.isAir()) {

            Block topBlock = getRegisteredBlock(CORN_TOP);

            if (topBlock == Blocks.AIR) {
                return changed;
            }

            BlockState matureTop =
                    withNamedProperty(
                            topBlock.defaultBlockState(),
                            "age",
                            "3"
                    );

            changed |= applyState(
                    level,
                    upper,
                    upperState,
                    matureTop,
                    context
            );

        } else if (getBlockId(upperState).equals(CORN_TOP)) {

            // 상단까지 성숙해야 실제 옥수수 수확 가능.
            changed |= applyState(
                    level,
                    upper,
                    upperState,
                    withNamedProperty(upperState, "age", "3"),
                    context
            );
        }

        return changed;
    }

    // ==================================================
    // Farmer's Respite 커피 성장
    // ==================================================

    private static boolean growCoffee(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        BlockPos base = normalizeCropPosition(level, pos);

        boolean changed = false;

        BlockState baseState = level.getBlockState(base);

        // ----------------------------------------------
        // 1. 초기 Coffee Bush -> 첫 번째 줄기
        // ----------------------------------------------

        if (getBlockId(baseState).equals(COFFEE_BUSH)
                && getNamedProperty(baseState, "half")
                        .equals("lower")) {

            BlockPos upper = base.above();
            BlockPos newTop = base.above(2);

            BlockState upperState = level.getBlockState(upper);

            if (getBlockId(upperState).equals(COFFEE_BUSH)
                    && getNamedProperty(upperState, "half")
                            .equals("upper")
                    && level.getBlockState(newTop).isAir()
                    && canAffect(level, base, context)
                    && canAffect(level, upper, context)
                    && canAffect(level, newTop, context)
                    && baseState.getBlock()
                            instanceof BonemealableBlock crop) {

                // 원본 구조 생성 함수 사용.
                // randomTick은 주변 작물을 침식하므로 호출하지 않음.
                crop.performBonemeal(
                        level,
                        level.getRandom(),
                        base,
                        baseState
                );

                changed |= level.getBlockState(base) != baseState;
            }
        }

        // ----------------------------------------------
        // 2. Coffee Stem -> Double Stem + Middle Stem
        // ----------------------------------------------

        baseState = level.getBlockState(base);

        if (getBlockId(baseState).equals(COFFEE_STEM)) {

            BlockPos topLower = base.above();
            BlockPos topUpper = base.above(2);
            BlockPos newTop = base.above(3);

            BlockState lowerState =
                    level.getBlockState(topLower);

            BlockState upperState =
                    level.getBlockState(topUpper);

            if (getBlockId(lowerState).equals(COFFEE_BUSH_TOP)
                    && getNamedProperty(lowerState, "half")
                            .equals("lower")
                    && getBlockId(upperState).equals(COFFEE_BUSH_TOP)
                    && getNamedProperty(upperState, "half")
                            .equals("upper")
                    && level.getBlockState(newTop).isAir()
                    && canAffect(level, base, context)
                    && canAffect(level, topLower, context)
                    && canAffect(level, topUpper, context)
                    && canAffect(level, newTop, context)
                    && lowerState.getBlock()
                            instanceof BonemealableBlock crop) {

                crop.performBonemeal(
                        level,
                        level.getRandom(),
                        topLower,
                        lowerState
                );

                changed |= level.getBlockState(base) != baseState;
            }
        }

        // ----------------------------------------------
        // 3. 기존 및 새로 생성한 결실 줄기 성숙
        // ----------------------------------------------

        for (int height = 0; height < 4; height++) {

            BlockPos target = base.above(height);

            BlockState state = level.getBlockState(target);

            String id = getBlockId(state);

            if (!COFFEE_BLOCKS.contains(id)) {
                break;
            }

            if (id.equals(COFFEE_STEM)
                    || id.equals(COFFEE_MIDDLE)) {

                changed |= applyState(
                        level,
                        target,
                        state,
                        withNamedProperty(state, "age", "2"),
                        context
                );

            } else if (id.equals(COFFEE_DOUBLE)) {

                // 두 결실 상태를 각각 최대화.
                BlockState grown =
                        withNamedProperty(state, "age", "2");

                grown = withNamedProperty(grown, "age1", "2");

                changed |= applyState(
                        level,
                        target,
                        state,
                        grown,
                        context
                );
            }
        }

        return changed;
    }

    // ==================================================
    // Farmer's Respite 차 성장
    // ==================================================

    private static boolean growTea(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        BlockPos base = normalizeCropPosition(level, pos);
        BlockPos upper = base.above();

        BlockState baseState = level.getBlockState(base);

        if (!canAffect(level, base, context)
                || !canAffect(level, upper, context)) {
            return false;
        }

        if (getNamedProperty(baseState, "stunted")
                .equals("true")) {
            return false;
        }

        boolean changed = false;

        // 어린 차나무 -> 두 블록 높이의 차나무.
        if (getBlockId(baseState).equals(SMALL_TEA_BUSH)
                && level.getBlockState(upper).isAir()
                && baseState.getBlock()
                        instanceof BonemealableBlock crop) {

            crop.performBonemeal(
                    level,
                    level.getRandom(),
                    base,
                    baseState
            );

            changed |= level.getBlockState(base) != baseState;
        }

        // 차나무 하단 및 상단 성숙.
        for (BlockPos target : List.of(base, upper)) {

            BlockState state = level.getBlockState(target);

            if (!getBlockId(state).equals(TEA_BUSH)) {
                continue;
            }

            if (getNamedProperty(state, "stunted")
                    .equals("true")) {
                continue;
            }

            changed |= applyState(
                    level,
                    target,
                    state,
                    withNamedProperty(state, "age", "3"),
                    context
            );
        }

        return changed;
    }

    // ==================================================
    // Kaleidoscope Tavern 포도 성장 및 결실
    // ==================================================

    private static boolean growGrapevine(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        BlockState trellis = level.getBlockState(pos);

        String cropId =
                GRAPE_VARIANTS.get(getBlockId(trellis));

        if (cropId == null) {
            return false;
        }

        if (!canAffect(level, pos, context)) {
            return false;
        }

        boolean changed = false;

        // 덩굴의 방향, 형태, waterlogged 속성 유지.
        changed |= applyState(
                level,
                pos,
                trellis,
                withNamedProperty(trellis, "age", "3"),
                context
        );

        BlockState grownTrellis =
                level.getBlockState(pos);

        if (!getNamedProperty(grownTrellis, "age")
                .equals("3")) {
            return changed;
        }

        BlockPos fruitPos = pos.below();

        if (!canAffect(level, fruitPos, context)) {
            return changed;
        }

        BlockState fruitState =
                level.getBlockState(fruitPos);

        // 이미 열매가 있다면 성숙시킴.
        if (getBlockId(fruitState).equals(cropId)) {

            changed |= applyState(
                    level,
                    fruitPos,
                    fruitState,
                    withNamedProperty(fruitState, "age", "5"),
                    context
            );

            return changed;
        }

        // 아래가 빈 공간일 때만 결실.
        if (!fruitState.isAir()) {
            return changed;
        }

        Block fruitBlock = getRegisteredBlock(cropId);

        if (fruitBlock == Blocks.AIR) {
            return changed;
        }

        BlockState matureFruit =
                withNamedProperty(
                        fruitBlock.defaultBlockState(),
                        "age",
                        "5"
                );

        changed |= applyState(
                level,
                fruitPos,
                fruitState,
                matureFruit,
                context
        );

        return changed;
    }

    // ==================================================
    // 과일나무 결실
    // ==================================================

    private static boolean growFruitLeaves(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        BlockState state = level.getBlockState(pos);

        String id = getBlockId(state);

        // 가위 또는 섬세한 손길로 확보해
        // 직접 배치한 장식용 나뭇잎은 제외.
        if (getNamedProperty(state, "persistent")
                .equals("true")) {
            return false;
        }

        // ----------------------------------------------
        // 두리안은 별도 구조
        // ----------------------------------------------

        if (id.equals("fruitsdelight:durian_leaves")) {
            return growDurian(level, pos, context);
        }

        // 나무에 연결되지 않은 소멸 예정 잎 제외.
        if (getNamedProperty(state, "distance")
                .equals("7")) {
            return false;
        }

        // ----------------------------------------------
        // Extra Delight 레몬
        // ----------------------------------------------

        if (id.startsWith("extradelight:")) {

            if (getNamedProperty(state, "sterile")
                    .equals("true")) {
                return false;
            }

            return applyState(
                    level,
                    pos,
                    state,
                    withNamedProperty(state, "age", "3"),
                    context
            );
        }

        // ----------------------------------------------
        // Fruits Delight 일반 과수
        // ----------------------------------------------

        return applyState(
                level,
                pos,
                state,
                withNamedProperty(state, "type", "fruits"),
                context
        );
    }

    // ==================================================
    // Fruits Delight 두리안 결실
    // ==================================================

    private static boolean growDurian(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        BlockState state = level.getBlockState(pos);

        String leafType = getNamedProperty(state, "leaf");
        String fruitType = getNamedProperty(state, "fruit");

        // 이미 아래쪽에 매달린 두리안.
        if (leafType.equals("bare")) {

            if (!level.getBlockState(pos.above())
                    .is(state.getBlock())) {
                return false;
            }

            if (fruitType.equals("none")
                    || fruitType.isEmpty()) {
                return false;
            }

            return applyState(
                    level,
                    pos,
                    state,
                    withNamedProperty(state, "fruit", "fruits"),
                    context
            );
        }

        if (getNamedProperty(state, "distance").equals("7")) {
            return false;
        }

        if (!leafType.equals("leaf")
                && !leafType.equals("budding")) {
            return false;
        }

        if (!canAffect(level, pos, context)) {
            return false;
        }

        // 정상적인 두리안은 나뭇잎 아래에 생성됨.
        BlockPos below = pos.below();

        BlockState belowState = level.getBlockState(below);

        // 기존 열매 성숙.
        if (belowState.is(state.getBlock())
                && getNamedProperty(belowState, "leaf")
                        .equals("bare")) {

            return applyState(
                    level,
                    below,
                    belowState,
                    withNamedProperty(
                            belowState,
                            "fruit",
                            "fruits"
                    ),
                    context
            );
        }

        if (!belowState.isAir()) {
            return false;
        }

        BlockState fruit =
                withNamedProperty(state, "leaf", "bare");

        fruit = withNamedProperty(fruit, "fruit", "fruits");
        fruit = withNamedProperty(fruit, "waterlogged", "false");

        return applyState(
                level,
                below,
                belowState,
                fruit,
                context
        );
    }

    // ==================================================
    // 일반 다중 블록 작물
    // ==================================================

    private static boolean growNativeCrop(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        BlockPos base = normalizeCropPosition(level, pos);
        BlockPos upper = base.above();

        if (!canAffect(level, base, context)
                || !canAffect(level, upper, context)) {
            return false;
        }

        boolean changed = false;

        for (int i = 0; i < MAX_GROWTH_ATTEMPTS; i++) {

            boolean canGrow = false;

            for (BlockPos target : List.of(base, upper)) {

                BlockState before =
                        level.getBlockState(target);

                if (!isSupportedCrop(before)) {
                    continue;
                }

                if (!(before.getBlock()
                        instanceof BonemealableBlock crop)) {
                    continue;
                }

                if (!crop.isValidBonemealTarget(
                        level,
                        target,
                        before
                )) {
                    continue;
                }

                canGrow = true;

                BlockState beforeBase =
                        level.getBlockState(base);

                BlockState beforeUpper =
                        level.getBlockState(upper);

                BoneMealItem.applyBonemeal(
                        new ItemStack(Items.BONE_MEAL),
                        level,
                        target,
                        context.getPlayer()
                );

                if (level.getBlockState(base) != beforeBase
                        || level.getBlockState(upper)
                                != beforeUpper) {

                    changed = true;
                }
            }

            if (!canGrow) {
                break;
            }
        }

        return changed;
    }

    // ==================================================
    // 사탕수수 및 선인장
    // ==================================================

    private static boolean growColumn(
            ServerLevel level,
            BlockPos pos,
            Block block,
            int maxHeight,
            UseOnContext context
    ) {
        BlockPos base = normalizeCropPosition(level, pos);

        boolean changed = false;

        for (int height = 1; height < maxHeight; height++) {

            BlockPos target = base.above(height);

            BlockState existing =
                    level.getBlockState(target);

            if (existing.is(block)) {
                continue;
            }

            if (!existing.isAir()) {
                break;
            }

            if (!canAffect(level, target, context)) {
                break;
            }

            if (applyState(
                    level,
                    target,
                    existing,
                    block.defaultBlockState(),
                    context
            )) {
                changed = true;
            } else {
                break;
            }
        }

        return changed;
    }

    // ==================================================
    // 블록 상태 적용
    // ==================================================

    private static boolean applyState(
            ServerLevel level,
            BlockPos pos,
            BlockState original,
            BlockState grown,
            UseOnContext context
    ) {
        if (original == grown) {
            return false;
        }

        if (!canAffect(level, pos, context)) {
            return false;
        }

        // 권한 검사 중 상태가 변경되었다면 덮어쓰지 않음.
        if (level.getBlockState(pos) != original) {
            return false;
        }

        if (!grown.canSurvive(level, pos)) {
            return false;
        }

        return level.setBlock(
                pos,
                grown,
                Block.UPDATE_ALL
        );
    }

    // ==================================================
    // 상호작용 권한 및 보호구역 검사
    // ==================================================

        // ==================================================
    // 상호작용 권한 및 보호구역 검사
    // ==================================================

    private static boolean canAffect(
            ServerLevel level,
            BlockPos pos,
            UseOnContext context
    ) {
        return FertilizerInteractionEvents.canAffect(
                level,
                pos,
                context
        );
    }

    // ==================================================
    // age 최대값
    // ==================================================

    private static BlockState getMaxAgeState(
            BlockState state
    ) {
        Property<?> property =
                state.getBlock()
                        .getStateDefinition()
                        .getProperty("age");

        if (!(property instanceof IntegerProperty age)) {
            return state;
        }

        int maxAge =
                age.getPossibleValues()
                        .stream()
                        .mapToInt(Integer::intValue)
                        .max()
                        .orElse(state.getValue(age));

        return state.setValue(age, maxAge);
    }

    // ==================================================
    // age 최대값
    // ==================================================

    // ==================================================
    // 레지스트리 및 BlockState 유틸리티
    // ==================================================

    private static Block getRegisteredBlock(String id) {

        return BuiltInRegistries.BLOCK.get(
                ResourceLocation.parse(id)
        );
    }

    private static String getBlockId(BlockState state) {

        return BuiltInRegistries.BLOCK
                .getKey(state.getBlock())
                .toString();
    }

    private static String getNamedProperty(
            BlockState state,
            String name
    ) {
        Property<?> property =
                state.getBlock()
                        .getStateDefinition()
                        .getProperty(name);

        if (property == null) {
            return "";
        }

        return readProperty(state, property);
    }

    private static <T extends Comparable<T>>
    String readProperty(
            BlockState state,
            Property<T> property
    ) {
        return property.getName(
                state.getValue(property)
        );
    }

    private static BlockState withNamedProperty(
            BlockState state,
            String name,
            String value
    ) {
        Property<?> property =
                state.getBlock()
                        .getStateDefinition()
                        .getProperty(name);

        if (property == null) {
            return state;
        }

        return writeProperty(state, property, value);
    }

    private static <T extends Comparable<T>>
    BlockState writeProperty(
            BlockState state,
            Property<T> property,
            String value
    ) {
        return property.getValue(value)
                .map(parsed ->
                        state.setValue(property, parsed)
                )
                .orElse(state);
    }

    private static TagKey<Block> createTag(
            String namespace,
            String path
    ) {
        return TagKey.create(
                Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(
                        namespace,
                        path
                )
        );
    }

    // ==================================================
    // 아이템 툴팁
    // ==================================================

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            List<Component> tooltipComponents,
            TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(
                stack,
                context,
                tooltipComponents,
                tooltipFlag
        );

        tooltipComponents.add(
                Component.translatable(
                        "tooltip.magoaddon.nitrogen_fertilizer"
                )
        );
    }
}