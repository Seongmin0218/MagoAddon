package com.seongmin0218.magoaddon.recipe;

import com.seongmin0218.magoaddon.registry.MagoItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Set;

public record FertilizerMixerRecipe(
        ResourceLocation id,
        List<ItemStack> ingredients,
        ItemStack result
) {

    public static final int CRAFT_TIME = 100;

    public static final int ENERGY_PER_CRAFT = 2400;

    public static final ResourceLocation SALTPETER_ID =
            ResourceLocation.fromNamespaceAndPath(
                    "immersiveengineering",
                    "dust_saltpeter"
            );

    private static final ResourceLocation BONE_MEAL_ID =
            ResourceLocation.withDefaultNamespace(
                    "bone_meal"
            );

    private static final ResourceLocation ROTTEN_FLESH_ID =
            ResourceLocation.withDefaultNamespace(
                    "rotten_flesh"
            );

    private static final Set<ResourceLocation>
            VALID_INPUTS = Set.of(
                    SALTPETER_ID,
                    BONE_MEAL_ID,
                    ROTTEN_FLESH_ID
            );

    // ==================================================
    // 질소비료 레시피 생성
    // ==================================================

    public static FertilizerMixerRecipe nitrogen() {

        Item saltpeter =
                BuiltInRegistries.ITEM.get(
                        SALTPETER_ID
                );

        // IE가 없는 독립 개발 환경에서는
        // 레시피를 등록하거나 제작하지 않음.
        if (saltpeter == Items.AIR) {
            return null;
        }

        return new FertilizerMixerRecipe(

                ResourceLocation.fromNamespaceAndPath(
                        "magoaddon",
                        "nitrogen_fertilizer"
                ),

                List.of(
                        new ItemStack(saltpeter, 1),
                        new ItemStack(Items.BONE_MEAL, 1),
                        new ItemStack(Items.ROTTEN_FLESH, 1)
                ),

                new ItemStack(
                        MagoItems.NITROGEN_FERTILIZER.get(),
                        1
                )
        );
    }

    // ==================================================
    // 기계 입력 아이템 검사
    // ==================================================

    public static boolean isValidInput(
            ItemStack stack
    ) {

        if (stack.isEmpty()) {
            return false;
        }

        ResourceLocation id =
                BuiltInRegistries.ITEM.getKey(
                        stack.getItem()
                );

        return VALID_INPUTS.contains(id);
    }
}