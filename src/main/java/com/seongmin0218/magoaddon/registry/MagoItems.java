
package com.seongmin0218.magoaddon.registry;

import com.seongmin0218.magoaddon.MagoAddon;
import com.seongmin0218.magoaddon.item.NitrogenFertilizerItem;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public final class MagoItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MagoAddon.MOD_ID);

    // 식용 및 비식용 아이템의 크리에이티브 탭 분류
    private static final List<DeferredItem<Item>> FOOD_ITEMS =
            new ArrayList<>();

    private static final List<DeferredItem<Item>> INGREDIENT_ITEMS =
            new ArrayList<>();

    // ==================================================
    // 기존 농부 콘텐츠
    // ==================================================

    public static final DeferredItem<BlockItem>
            FERTILIZER_MIXER = ITEMS.registerSimpleBlockItem(
                    "fertilizer_mixer",
                    MagoBlocks.FERTILIZER_MIXER
            );

    public static final DeferredItem<Item>
            NITROGEN_FERTILIZER = ITEMS.register(
                    "nitrogen_fertilizer",
                    () -> new NitrogenFertilizerItem(
                            new Item.Properties()
                                    .stacksTo(64)
                    )
            );

    // ==================================================
    // 요리사 - 희귀 식재료
    // ==================================================

    public static final DeferredItem<Item> MYRMEX_EXTRACT =
            registerIngredient("myrmex_extract");

    public static final DeferredItem<Item> STYMPHALIAN_MEAT =
            registerFood("stymphalian_meat", 3, 0.3F);

    public static final DeferredItem<Item> YUKI_ONNA_FROST_CRYSTAL =
            registerIngredient("yuki_onna_frost_crystal");

    public static final DeferredItem<Item> HULLBREAKER_FILLET =
            registerFood("hullbreaker_fillet", 2, 0.3F);

    public static final DeferredItem<Item> AMETHYST_TRUFFLE =
            registerFood("amethyst_truffle", 2, 0.3F);

    public static final DeferredItem<Item> CELESTIAL_VEGETABLE =
            registerFood("celestial_vegetable", 3, 0.6F);

    public static final DeferredItem<Item> RAINBOW_BERRY =
            registerFood("rainbow_berry", 4, 0.3F);

    public static final DeferredItem<Item> FLOWER_OF_EVIL =
            registerIngredient("flower_of_evil");

    public static final DeferredItem<Item> LOVE_CHESTNUTS =
            registerFood("love_chestnuts", 2, 0.3F);

    public static final DeferredItem<Item> JAM_OF_CROSSED_LOVE =
            registerFood("jam_of_crossed_love", 2, 0.3F);

    // ==================================================
    // 요리사 - 화룡 꼬리살
    // ==================================================

    public static final DeferredItem<Item> FIRE_DRAGON_TAIL_RED =
            registerFood("fire_dragon_tail_red", 3, 0.3F);

    public static final DeferredItem<Item> FIRE_DRAGON_TAIL_GREEN =
            registerFood("fire_dragon_tail_green", 3, 0.3F);

    public static final DeferredItem<Item> FIRE_DRAGON_TAIL_BRONZE =
            registerFood("fire_dragon_tail_bronze", 3, 0.3F);

    public static final DeferredItem<Item> FIRE_DRAGON_TAIL_GRAY =
            registerFood("fire_dragon_tail_gray", 3, 0.3F);

    // ==================================================
    // 요리사 - 빙룡 꼬리살
    // ==================================================

    public static final DeferredItem<Item> ICE_DRAGON_TAIL_BLUE =
            registerFood("ice_dragon_tail_blue", 3, 0.3F);

    public static final DeferredItem<Item> ICE_DRAGON_TAIL_SAPPHIRE =
            registerFood("ice_dragon_tail_sapphire", 3, 0.3F);

    public static final DeferredItem<Item> ICE_DRAGON_TAIL_SILVER =
            registerFood("ice_dragon_tail_silver", 3, 0.3F);

    public static final DeferredItem<Item> ICE_DRAGON_TAIL_WHITE =
            registerFood("ice_dragon_tail_white", 3, 0.3F);

    // ==================================================
    // 요리사 - 조리 중간재
    // ==================================================

    public static final DeferredItem<Item> COCKATRICE_EGG_WASH =
            registerIngredient("cockatrice_egg_wash");

    public static final DeferredItem<Item> THERMIDOR_SAUCE =
            registerIngredient("thermidor_sauce");

    public static final DeferredItem<Item> DUXELLES =
            registerFood("duxelles", 2, 0.3F);

    public static final DeferredItem<Item> STYMPHALIAN_MEAT_BRANDY_AGED =
            registerIngredient("stymphalian_meat_brandy_aged");

    public static final DeferredItem<Item> PASTRY_SHEET =
            registerFood("pastry_sheet", 2, 0.3F);

    public static final DeferredItem<Item> FROST_CREAM =
            registerFood("frost_cream", 2, 0.3F);

    public static final DeferredItem<Item> CHOUX =
            registerFood("choux", 3, 0.3F);

    public static final DeferredItem<Item> ROLL_CAKE_SHEET =
            registerFood("roll_cake_sheet", 3, 0.3F);

    public static final DeferredItem<Item> JOCONDE_SHEET =
            registerFood("joconde_sheet", 3, 0.3F);

    // ==================================================
    // 아이템 등록 헬퍼
    // ==================================================

    private static DeferredItem<Item> registerIngredient(String name) {

        DeferredItem<Item> item = ITEMS.register(
                name,
                () -> new Item(
                        new Item.Properties()
                                .stacksTo(64)
                )
        );

        INGREDIENT_ITEMS.add(item);

        return item;
    }

    private static DeferredItem<Item> registerFood(
            String name,
            int nutrition,
            float saturationModifier
    ) {

        DeferredItem<Item> item = ITEMS.register(
                name,
                () -> new Item(
                        new Item.Properties()
                                .stacksTo(64)
                                .food(
                                        new FoodProperties.Builder()
                                                .nutrition(nutrition)
                                                .saturationModifier(saturationModifier)
                                                .build()
                                )
                )
        );

        FOOD_ITEMS.add(item);

        return item;
    }

    // ==================================================
    // 이벤트 등록
    // ==================================================

    public static void register(IEventBus modEventBus) {

        ITEMS.register(modEventBus);

        modEventBus.addListener(
                MagoItems::addCreativeTabContents
        );
    }

    private static void addCreativeTabContents(
            BuildCreativeModeTabContentsEvent event
    ) {

        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(FERTILIZER_MIXER.get());
        }

        if (event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) {

            event.accept(NITROGEN_FERTILIZER.get());

            for (DeferredItem<Item> item : INGREDIENT_ITEMS) {
                event.accept(item.get());
            }
        }

        if (event.getTabKey().equals(CreativeModeTabs.FOOD_AND_DRINKS)) {

            for (DeferredItem<Item> item : FOOD_ITEMS) {
                event.accept(item.get());
            }
        }
    }

    private MagoItems() {
    }
}
