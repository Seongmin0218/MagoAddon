package com.seongmin0218.magoaddon.integration.jei;

import com.seongmin0218.magoaddon.MagoAddon;
import com.seongmin0218.magoaddon.client.screen.FertilizerMixerScreen;
import com.seongmin0218.magoaddon.recipe.FertilizerMixerRecipe;
import com.seongmin0218.magoaddon.registry.MagoItems;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

@JeiPlugin
public class MagoJeiPlugin implements IModPlugin {

    private static final ResourceLocation PLUGIN_ID =
            ResourceLocation.fromNamespaceAndPath(
                    MagoAddon.MOD_ID,
                    "jei_plugin"
            );

    // ==================================================
    // 플러그인 ID
    // ==================================================

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    // ==================================================
    // JEI 카테고리 등록
    // ==================================================

    @Override
    public void registerCategories(
            IRecipeCategoryRegistration registration
    ) {

        registration.addRecipeCategories(

                new FertilizerMixerCategory(
                        registration.getJeiHelpers()
                                .getGuiHelper()
                )
        );
    }

    // ==================================================
    // 질소비료 레시피 등록
    // ==================================================

    @Override
    public void registerRecipes(
            IRecipeRegistration registration
    ) {

        FertilizerMixerRecipe recipe =
                FertilizerMixerRecipe.nitrogen();

        if (recipe == null) {
            return;
        }

        registration.addRecipes(
                FertilizerMixerCategory.TYPE,
                List.of(recipe)
        );
    }

    // ==================================================
    // 제작 설비 등록
    // ==================================================

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration
    ) {

        registration.addRecipeCatalyst(

                new ItemStack(
                        MagoItems.FERTILIZER_MIXER.get()
                ),

                FertilizerMixerCategory.TYPE
        );
    }

    // ==================================================
    // 실제 배합기 GUI의 레시피 조회 영역
    // ==================================================

    @Override
    public void registerGuiHandlers(
            IGuiHandlerRegistration registration
    ) {

        registration.addRecipeClickArea(

                FertilizerMixerScreen.class,

                85,
                39,

                22,
                15,

                FertilizerMixerCategory.TYPE
        );
    }
}