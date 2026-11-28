package com.seongmin0218.magoaddon.integration.jei;

import com.seongmin0218.magoaddon.MagoAddon;
import com.seongmin0218.magoaddon.recipe.FertilizerMixerRecipe;
import com.seongmin0218.magoaddon.registry.MagoItems;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class FertilizerMixerCategory
        implements IRecipeCategory<FertilizerMixerRecipe> {

    public static final RecipeType<FertilizerMixerRecipe>
            TYPE = RecipeType.create(
                    MagoAddon.MOD_ID,
                    "fertilizer_mixing",
                    FertilizerMixerRecipe.class
            );

    private static final ResourceLocation GUI_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    MagoAddon.MOD_ID,
                    "textures/gui/fertilizer_mixer_gui.png"
            );

    private static final int WIDTH = 144;
    private static final int HEIGHT = 70;

    private final IDrawable icon;
    private final IDrawable slotBackground;
    private final IDrawable progressArrow;

    public FertilizerMixerCategory(
            IGuiHelper guiHelper
    ) {

        this.icon =
                guiHelper.createDrawableIngredient(
                        VanillaTypes.ITEM_STACK,
                        new ItemStack(
                                MagoItems.FERTILIZER_MIXER.get()
                        )
                );

        // 기존 GUI 재료 슬롯 테두리 사용.
        this.slotBackground =
                guiHelper.createDrawable(
                        GUI_TEXTURE,
                        37,
                        28,
                        18,
                        18
                );

        // 기존 GUI 작동 화살표 사용.
        this.progressArrow =
                guiHelper.createDrawable(
                        GUI_TEXTURE,
                        208,
                        16,
                        22,
                        15
                );
    }

    // ==================================================
    // 카테고리 기본 정보
    // ==================================================

    @Override
    public RecipeType<FertilizerMixerRecipe>
    getRecipeType() {

        return TYPE;
    }

    @Override
    public Component getTitle() {

        return Component.translatable(
                "container.magoaddon.fertilizer_mixer"
        );
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public ResourceLocation getRegistryName(
            FertilizerMixerRecipe recipe
    ) {

        return recipe.id();
    }

    // ==================================================
    // 레시피 슬롯
    // ==================================================

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            FertilizerMixerRecipe recipe,
            IFocusGroup focuses
    ) {

        int[][] positions = {
                {16, 6},
                {34, 6},
                {16, 24},
                {34, 24}
        };

        int count = Math.min(
                positions.length,
                recipe.ingredients().size()
        );

        for (int i = 0; i < count; i++) {

            builder.addSlot(
                            RecipeIngredientRole.INPUT,
                            positions[i][0],
                            positions[i][1]
                    )

                    .setBackground(
                            slotBackground,
                            -1,
                            -1
                    )

                    .addItemStack(
                            recipe.ingredients().get(i)
                    );
        }

        builder.addSlot(
                        RecipeIngredientRole.OUTPUT,
                        112,
                        15
                )

                .setBackground(
                        slotBackground,
                        -1,
                        -1
                )

                .addItemStack(
                        recipe.result()
                );
    }

    // ==================================================
    // 제작 공정 및 정보 렌더링
    // ==================================================

    @Override
    public void draw(
            FertilizerMixerRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics graphics,
            double mouseX,
            double mouseY
    ) {

        // 비어 있는 네 번째 재료 슬롯.
        if (recipe.ingredients().size() < 4) {

            slotBackground.draw(
                    graphics,
                    33,
                    23
            );
        }

        progressArrow.draw(
                graphics,
                72,
                15
        );

        Minecraft minecraft =
                Minecraft.getInstance();

        graphics.drawString(

                minecraft.font,

                Component.translatable(
                        "jei.magoaddon.fertilizer_mixer.time",
                        FertilizerMixerRecipe.CRAFT_TIME / 20
                ),

                15,
                48,
                0x404040,
                false
        );

        graphics.drawString(

                minecraft.font,

                Component.translatable(
                        "jei.magoaddon.fertilizer_mixer.energy",
                        FertilizerMixerRecipe.ENERGY_PER_CRAFT
                ),

                15,
                59,
                0x404040,
                false
        );
    }
}