package com.seongmin0218.magoaddon.client.screen;

import com.seongmin0218.magoaddon.MagoAddon;
import com.seongmin0218.magoaddon.menu.FertilizerMixerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class FertilizerMixerScreen
        extends AbstractContainerScreen<FertilizerMixerMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(
                    MagoAddon.MOD_ID,
                    "textures/gui/fertilizer_mixer_gui.png"
            );

    // ==================================================
    // GUI 크기
    // ==================================================

    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 185;

    // ==================================================
    // 전력 게이지
    // ==================================================

    private static final int ENERGY_X = 10;
    private static final int ENERGY_Y = 20;

    private static final int ENERGY_WIDTH = 10;
    private static final int ENERGY_HEIGHT = 52;

    private static final int ENERGY_TEXTURE_X = 193;
    private static final int ENERGY_TEXTURE_Y = 16;

    // ==================================================
    // 제작 진행 화살표
    // ==================================================

    private static final int PROGRESS_X = 85;
    private static final int PROGRESS_Y = 39;

    private static final int PROGRESS_WIDTH = 22;
    private static final int PROGRESS_HEIGHT = 15;

    private static final int PROGRESS_TEXTURE_X = 208;
    private static final int PROGRESS_TEXTURE_Y = 16;

    // ==================================================
    // 자동화 버튼
    // ==================================================

    private Button automationButton;

    public FertilizerMixerScreen(
            FertilizerMixerMenu menu,
            Inventory playerInventory,
            Component title
    ) {

        super(menu, playerInventory, title);

        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;

        this.titleLabelX = 8;
        this.titleLabelY = 6;

        this.inventoryLabelX = 8;
        this.inventoryLabelY = 91;
    }

    // ==================================================
    // GUI 초기화
    // ==================================================

    @Override
    protected void init() {

        super.init();

        automationButton = addRenderableWidget(

                Button.builder(
                        getAutomationButtonText(),

                        button -> {

                            if (minecraft != null
                                    && minecraft.gameMode != null) {

                                minecraft.gameMode
                                        .handleInventoryButtonClick(
                                                menu.containerId,
                                                FertilizerMixerMenu
                                                        .AUTOMATION_BUTTON_ID
                                        );
                            }
                        }
                )

                .bounds(
                        leftPos + 79,
                        topPos + 66,
                        89,
                        20
                )

                .build()
        );

        updateAutomationButton();
    }

    // ==================================================
    // 서버 동기화에 따른 버튼 갱신
    // ==================================================

    @Override
    protected void containerTick() {

        super.containerTick();

        updateAutomationButton();
    }

    private Component getAutomationButtonText() {

        return Component.translatable(

                menu.isAutomationEnabled()

                        ? "gui.magoaddon.fertilizer_mixer.automation_on"

                        : "gui.magoaddon.fertilizer_mixer.automation_off"
        );
    }

    private void updateAutomationButton() {

        if (automationButton == null) {
            return;
        }

        automationButton.setMessage(
                getAutomationButtonText()
        );

        automationButton.setTooltip(

                Tooltip.create(
                        Component.translatable(

                                menu.isAutomationEnabled()

                                        ? "gui.magoaddon.fertilizer_mixer.automation_on.tooltip"

                                        : "gui.magoaddon.fertilizer_mixer.automation_off.tooltip"
                        )
                )
        );
    }

    // ==================================================
    // GUI 배경
    // ==================================================

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {

        graphics.blit(
                TEXTURE,
                leftPos,
                topPos,
                0,
                0,
                imageWidth,
                imageHeight
        );

        renderEnergyBar(graphics);
        renderProgressArrow(graphics);
    }

    // ==================================================
    // 전력 게이지 렌더링
    // ==================================================

    private void renderEnergyBar(
            GuiGraphics graphics
    ) {

        int maxEnergy = menu.getMaxEnergy();

        if (maxEnergy <= 0) {
            return;
        }

        int filledHeight = Mth.clamp(

                menu.getEnergy()
                        * ENERGY_HEIGHT
                        / maxEnergy,

                0,

                ENERGY_HEIGHT
        );

        if (filledHeight <= 0) {
            return;
        }

        int emptyHeight =
                ENERGY_HEIGHT - filledHeight;

        graphics.blit(
                TEXTURE,

                leftPos + ENERGY_X,
                topPos + ENERGY_Y + emptyHeight,

                ENERGY_TEXTURE_X,
                ENERGY_TEXTURE_Y + emptyHeight,

                ENERGY_WIDTH,
                filledHeight
        );
    }

    // ==================================================
    // 제작 진행 화살표 렌더링
    // ==================================================

    private void renderProgressArrow(
            GuiGraphics graphics
    ) {

        int maxProgress = menu.getMaxProgress();

        if (maxProgress <= 0) {
            return;
        }

        int filledWidth = Mth.clamp(

                menu.getProgress()
                        * PROGRESS_WIDTH
                        / maxProgress,

                0,

                PROGRESS_WIDTH
        );

        if (filledWidth <= 0) {
            return;
        }

        graphics.blit(
                TEXTURE,

                leftPos + PROGRESS_X,
                topPos + PROGRESS_Y,

                PROGRESS_TEXTURE_X,
                PROGRESS_TEXTURE_Y,

                filledWidth,
                PROGRESS_HEIGHT
        );
    }

    // ==================================================
    // 전체 GUI 렌더링 및 툴팁
    // ==================================================

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {

        super.render(
                graphics,
                mouseX,
                mouseY,
                partialTick
        );

        renderTooltip(
                graphics,
                mouseX,
                mouseY
        );

        renderMachineTooltips(
                graphics,
                mouseX,
                mouseY
        );
    }

    private void renderMachineTooltips(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {

        // 전력 게이지 툴팁
        if (isHovering(
                9,
                19,
                12,
                54,
                mouseX,
                mouseY
        )) {

            graphics.renderTooltip(

                    font,

                    Component.translatable(
                            "tooltip.magoaddon.fertilizer_mixer.energy",
                            menu.getEnergy(),
                            menu.getMaxEnergy()
                    ),

                    mouseX,

                    mouseY
            );
        }

        // 제작 진행도 툴팁
        if (isHovering(
                PROGRESS_X,
                PROGRESS_Y,
                PROGRESS_WIDTH,
                PROGRESS_HEIGHT,
                mouseX,
                mouseY
        )) {

            int percentage = Mth.clamp(

                    menu.getProgress() * 100
                            / Math.max(
                                    1,
                                    menu.getMaxProgress()
                            ),

                    0,

                    100
            );

            graphics.renderTooltip(

                    font,

                    Component.translatable(
                            "tooltip.magoaddon.fertilizer_mixer.progress",
                            percentage
                    ),

                    mouseX,

                    mouseY
            );
        }
    }
}