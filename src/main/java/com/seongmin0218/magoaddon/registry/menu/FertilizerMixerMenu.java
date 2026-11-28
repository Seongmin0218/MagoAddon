package com.seongmin0218.magoaddon.menu;

import com.seongmin0218.magoaddon.blockentity.FertilizerMixerBlockEntity;
import com.seongmin0218.magoaddon.registry.MagoMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class FertilizerMixerMenu extends AbstractContainerMenu {

    // ==================================================
    // 슬롯 인덱스
    // ==================================================

    public static final int INPUT_START = 0;
    public static final int INPUT_END = 4;

    public static final int OUTPUT_SLOT = 4;

    public static final int PLAYER_INV_START = 5;
    public static final int PLAYER_INV_END = 32;

    public static final int HOTBAR_START = 32;
    public static final int HOTBAR_END = 41;

    public static final int AUTOMATION_BUTTON_ID = 0;

    // ==================================================
    // 동기화 데이터 인덱스
    // ==================================================

    private static final int DATA_ENERGY = 0;
    private static final int DATA_PROGRESS = 1;
    private static final int DATA_AUTOMATION = 2;
    private static final int DATA_COUNT = 3;

    private final FertilizerMixerBlockEntity mixer;
    private final ContainerData data;

    // ==================================================
    // 클라이언트 생성자
    // ==================================================

    public FertilizerMixerMenu(
            int containerId,
            Inventory playerInventory
    ) {

        this(
                containerId,
                playerInventory,
                null,
                new ItemStackHandler(
                        FertilizerMixerBlockEntity.TOTAL_SLOT_COUNT
                ),
                new SimpleContainerData(DATA_COUNT)
        );
    }

    // ==================================================
    // 서버 생성자
    // ==================================================

    public FertilizerMixerMenu(
            int containerId,
            Inventory playerInventory,
            FertilizerMixerBlockEntity mixer
    ) {

        this(
                containerId,
                playerInventory,
                mixer,
                mixer.getInventory(),
                createServerData(mixer)
        );
    }

    // ==================================================
    // 공통 생성자
    // ==================================================

    private FertilizerMixerMenu(
            int containerId,
            Inventory playerInventory,
            FertilizerMixerBlockEntity mixer,
            ItemStackHandler inventory,
            ContainerData data
    ) {

        super(
                MagoMenus.FERTILIZER_MIXER.get(),
                containerId
        );

        this.mixer = mixer;
        this.data = data;

        checkContainerDataCount(data, DATA_COUNT);

        // 재료 슬롯 4개
        addMixerSlot(inventory, 0, 38, 29);
        addMixerSlot(inventory, 1, 56, 29);
        addMixerSlot(inventory, 2, 38, 47);
        addMixerSlot(inventory, 3, 56, 47);

        // 결과물 슬롯
        addMixerSlot(inventory, 4, 120, 39);

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        addDataSlots(data);
    }

    // ==================================================
    // 기계 슬롯
    // ==================================================

    private void addMixerSlot(
            ItemStackHandler inventory,
            int index,
            int x,
            int y
    ) {

        addSlot(
                new SlotItemHandler(inventory, index, x, y) {

                    @Override
                    public boolean mayPlace(ItemStack stack) {

                        // 결과물 슬롯에는 직접 투입 불가능.
                        if (index == OUTPUT_SLOT) {
                            return false;
                        }

                        return FertilizerMixerBlockEntity
                                .isInputItem(stack)
                                && super.mayPlace(stack);
                    }

                    @Override
                    public void setChanged() {

                        super.setChanged();

                        if (mixer != null) {
                            mixer.setChanged();
                        }
                    }
                }
        );
    }

    // ==================================================
    // 플레이어 인벤토리
    // ==================================================

    private void addPlayerInventory(
            Inventory playerInventory
    ) {

        for (int row = 0; row < 3; row++) {

            for (int column = 0; column < 9; column++) {

                addSlot(
                        new Slot(
                                playerInventory,
                                column + row * 9 + 9,
                                8 + column * 18,
                                103 + row * 18
                        )
                );
            }
        }
    }

    private void addPlayerHotbar(
            Inventory playerInventory
    ) {

        for (int column = 0; column < 9; column++) {

            addSlot(
                    new Slot(
                            playerInventory,
                            column,
                            8 + column * 18,
                            161
                    )
            );
        }
    }

    // ==================================================
    // 서버 데이터 동기화
    // ==================================================

    private static ContainerData createServerData(
            FertilizerMixerBlockEntity mixer
    ) {

        return new ContainerData() {

            @Override
            public int get(int index) {

                return switch (index) {

                    case DATA_ENERGY ->
                            mixer.getEnergyStored();

                    case DATA_PROGRESS ->
                            mixer.getProgress();

                    case DATA_AUTOMATION ->
                            mixer.isAutomationEnabled() ? 1 : 0;

                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {

                // 서버 데이터는 읽기 전용.
                // 클라이언트가 전력이나 진행도를 변경할 수 없음.
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };
    }

    // ==================================================
    // GUI 데이터 접근
    // ==================================================

    public int getEnergy() {
        return data.get(DATA_ENERGY);
    }

    public int getMaxEnergy() {
        return FertilizerMixerBlockEntity.MAX_ENERGY;
    }

    public int getProgress() {
        return data.get(DATA_PROGRESS);
    }

    public int getMaxProgress() {
        return FertilizerMixerBlockEntity.CRAFT_TIME;
    }

    public boolean isAutomationEnabled() {
        return data.get(DATA_AUTOMATION) != 0;
    }

    // ==================================================
    // 메뉴 유효성 및 농부 자격 검사
    // ==================================================

    @Override
    public boolean stillValid(Player player) {

        // 클라이언트 메뉴는 서버에서 유효성을 판단.
        if (mixer == null) {
            return player.level().isClientSide;
        }

        if (!FertilizerMixerBlockEntity.canUse(player)) {
            return false;
        }

        if (mixer.isRemoved()
                || mixer.getLevel() == null
                || mixer.getLevel() != player.level()) {

            return false;
        }

        BlockPos pos = mixer.getBlockPos();

        // 다른 블록 또는 새 BlockEntity로 교체되었는지 검사.
        if (player.level().getBlockEntity(pos) != mixer) {
            return false;
        }

        return player.distanceToSqr(
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D
        ) <= 64.0D;
    }

    // ==================================================
    // 일반 슬롯 조작
    // ==================================================

    @Override
    public void clicked(
            int slotId,
            int button,
            ClickType clickType,
            Player player
    ) {

        if (!stillValid(player)) {
            return;
        }

        super.clicked(
                slotId,
                button,
                clickType,
                player
        );
    }

    // ==================================================
    // 자동화 토글 버튼
    // ==================================================

    @Override
    public boolean clickMenuButton(
            Player player,
            int buttonId
    ) {

        if (buttonId != AUTOMATION_BUTTON_ID
                || mixer == null
                || !stillValid(player)
                || player.containerMenu != this) {

            return false;
        }

        mixer.setAutomationEnabled(
                !mixer.isAutomationEnabled()
        );

        return true;
    }

    // ==================================================
    // Shift + 클릭
    // ==================================================

    @Override
    public ItemStack quickMoveStack(
            Player player,
            int index
    ) {

        if (!stillValid(player)
                || index < 0
                || index >= slots.size()) {

            return ItemStack.EMPTY;
        }

        Slot slot = slots.get(index);

        if (!slot.hasItem()
                || !slot.mayPickup(player)) {

            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = slot.getItem();
        ItemStack originalStack = sourceStack.copy();

        // 기계 인벤토리 -> 플레이어 인벤토리
        if (index < PLAYER_INV_START) {

            if (!moveItemStackTo(
                    sourceStack,
                    PLAYER_INV_START,
                    HOTBAR_END,
                    true
            )) {

                return ItemStack.EMPTY;
            }

        } else {

            // 플레이어 인벤토리 -> 기계 재료 슬롯
            boolean movedToMixer = false;

            if (FertilizerMixerBlockEntity
                    .isInputItem(sourceStack)) {

                movedToMixer = moveItemStackTo(
                        sourceStack,
                        INPUT_START,
                        INPUT_END,
                        false
                );
            }

            // 기계에 넣을 수 없다면 일반 인벤토리 이동
            if (!movedToMixer) {

                if (index < PLAYER_INV_END) {

                    if (!moveItemStackTo(
                            sourceStack,
                            HOTBAR_START,
                            HOTBAR_END,
                            false
                    )) {

                        return ItemStack.EMPTY;
                    }

                } else {

                    if (!moveItemStackTo(
                            sourceStack,
                            PLAYER_INV_START,
                            PLAYER_INV_END,
                            false
                    )) {

                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        if (sourceStack.isEmpty()) {

            slot.set(ItemStack.EMPTY);

        } else {

            slot.setChanged();
        }

        if (sourceStack.getCount()
                == originalStack.getCount()) {

            return ItemStack.EMPTY;
        }

        slot.onTake(player, sourceStack);

        return originalStack;
    }
}