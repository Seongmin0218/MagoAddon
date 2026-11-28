package com.seongmin0218.magoaddon.blockentity;

import com.seongmin0218.magoaddon.block.FertilizerMixerBlock;
import com.seongmin0218.magoaddon.recipe.FertilizerMixerRecipe;
import com.seongmin0218.magoaddon.registry.MagoBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

public class FertilizerMixerBlockEntity extends BlockEntity {

    // ==================================================
    // 기계 기본 설정
    // ==================================================

    public static final int MAX_ENERGY = 16000;

    public static final int ENERGY_PER_CRAFT =
            FertilizerMixerRecipe.ENERGY_PER_CRAFT;

    public static final int CRAFT_TIME =
            FertilizerMixerRecipe.CRAFT_TIME;

    public static final int ENERGY_PER_TICK =
            ENERGY_PER_CRAFT / CRAFT_TIME;

    public static final int INPUT_SLOT_COUNT = 4;
    public static final int OUTPUT_SLOT = 4;
    public static final int TOTAL_SLOT_COUNT = 5;

    public static final String REQUIRED_SKILL_TAG =
            "ps_farm_fertilizer";

    // ==================================================
    // 기계 상태
    // ==================================================

    private int energy = 0;
    private int progress = 0;
    private boolean automationEnabled = false;

    // ==================================================
    // 내부 인벤토리
    // ==================================================

    private final ItemStackHandler inventory =
            new ItemStackHandler(TOTAL_SLOT_COUNT) {

                @Override
                protected void onContentsChanged(int slot) {

                    FertilizerMixerBlockEntity.this
                            .setChanged();
                }
            };

    // ==================================================
    // 외부 FE Capability
    // ==================================================

    private final IEnergyStorage energyStorage =
            new IEnergyStorage() {

                @Override
                public int receiveEnergy(
                        int maxReceive,
                        boolean simulate
                ) {

                    if (maxReceive <= 0
                            || isRemoved()
                            || level == null
                            || level.isClientSide) {

                        return 0;
                    }

                    int received = Math.min(
                            maxReceive,
                            MAX_ENERGY - energy
                    );

                    if (!simulate && received > 0) {

                        energy += received;
                        setChanged();
                    }

                    return received;
                }

                @Override
                public int extractEnergy(
                        int maxExtract,
                        boolean simulate
                ) {

                    // 외부 전력 추출 차단.
                    return 0;
                }

                @Override
                public int getEnergyStored() {
                    return energy;
                }

                @Override
                public int getMaxEnergyStored() {
                    return MAX_ENERGY;
                }

                @Override
                public boolean canExtract() {
                    return false;
                }

                @Override
                public boolean canReceive() {
                    return true;
                }
            };

    // ==================================================
    // 생성자
    // ==================================================

    public FertilizerMixerBlockEntity(
            BlockPos pos,
            BlockState state
    ) {

        super(
                MagoBlockEntities.FERTILIZER_MIXER.get(),
                pos,
                state
        );
    }

    // ==================================================
    // 전력 접근 및 내부 소비
    // ==================================================

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public int getEnergyStored() {
        return energy;
    }

    public int getMaxEnergyStored() {
        return MAX_ENERGY;
    }

    public boolean hasEnergy(int amount) {

        return amount >= 0
                && energy >= amount;
    }

    public boolean consumeEnergy(int amount) {

        if (level == null
                || level.isClientSide
                || isRemoved()
                || amount <= 0
                || energy < amount) {

            return false;
        }

        energy -= amount;

        setChanged();

        return true;
    }

    // ==================================================
    // 내부 인벤토리 접근
    // ==================================================

    public ItemStackHandler getInventory() {
        return inventory;
    }

    // ==================================================
    // 서버 틱 처리
    // ==================================================

    public static void serverTick(
            Level level,
            BlockPos pos,
            BlockState state,
            FertilizerMixerBlockEntity mixer
    ) {

        if (level.isClientSide
                || mixer.isRemoved()) {

            return;
        }

        boolean working = mixer.tickCrafting();

        // 작동 여부 변경 시에만 모델 전환.
        if (state.getValue(FertilizerMixerBlock.LIT)
                != working) {

            level.setBlock(
                    pos,
                    state.setValue(
                            FertilizerMixerBlock.LIT,
                            working
                    ),
                    Block.UPDATE_CLIENTS
            );
        }
    }

    // ==================================================
    // 제작 진행
    // ==================================================

    private boolean tickCrafting() {

        FertilizerMixerRecipe recipe =
                FertilizerMixerRecipe.nitrogen();

        // IE 미설치 등으로 레시피를 사용할 수 없는 경우.
        if (recipe == null) {

            setProgress(0);

            return false;
        }

        // ----------------------------------------------
        // 1. 재료 탐색
        // ----------------------------------------------

        int[] ingredientSlots =
                findIngredientSlots(
                        recipe.ingredients()
                );

        // 재료가 부족하면 진행도 초기화.
        if (ingredientSlots == null) {

            setProgress(0);

            return false;
        }

        // ----------------------------------------------
        // 2. 결과물 슬롯 검사
        // ----------------------------------------------

        // 결과물 슬롯이 가득 차면 진행도 유지.
        if (!canAcceptResult(recipe.result())) {

            return false;
        }

        // ----------------------------------------------
        // 3. 전력 검사
        // ----------------------------------------------

        // 전력 부족 시 진행도 유지.
        if (!hasEnergy(ENERGY_PER_TICK)) {

            return false;
        }

        // 비정상 진행도 데이터 초기화.
        if (progress >= CRAFT_TIME) {

            setProgress(0);
        }

        // ----------------------------------------------
        // 4. 전력 소비
        // ----------------------------------------------

        if (!consumeEnergy(ENERGY_PER_TICK)) {

            return false;
        }

        // ----------------------------------------------
        // 5. 제작 진행
        // ----------------------------------------------

        setProgress(progress + 1);

        // ----------------------------------------------
        // 6. 제작 완료
        // ----------------------------------------------

        if (progress >= CRAFT_TIME) {

            finishCraft(
                    recipe,
                    ingredientSlots
            );

            setProgress(0);
        }

        return true;
    }

    // ==================================================
    // 공통 레시피 기반 재료 슬롯 탐색
    // ==================================================

    private int[] findIngredientSlots(
            List<ItemStack> ingredients
    ) {

        int[] slots =
                new int[ingredients.size()];

        boolean[] usedSlots =
                new boolean[INPUT_SLOT_COUNT];

        for (int ingredientIndex = 0;
             ingredientIndex < ingredients.size();
             ingredientIndex++) {

            ItemStack ingredient =
                    ingredients.get(ingredientIndex);

            int foundSlot = -1;

            for (int slot = 0;
                 slot < INPUT_SLOT_COUNT;
                 slot++) {

                if (usedSlots[slot]) {

                    continue;
                }

                ItemStack existing =
                        inventory.getStackInSlot(slot);

                if (existing.isEmpty()) {

                    continue;
                }

                if (existing.is(ingredient.getItem())
                        && existing.getCount()
                                >= ingredient.getCount()) {

                    foundSlot = slot;

                    break;
                }
            }

            if (foundSlot < 0) {

                return null;
            }

            slots[ingredientIndex] = foundSlot;

            usedSlots[foundSlot] = true;
        }

        return slots;
    }

    // ==================================================
    // 결과물 슬롯 검사
    // ==================================================

    private boolean canAcceptResult(ItemStack result) {

        if (result.isEmpty()) {

            return false;
        }

        ItemStack output =
                inventory.getStackInSlot(OUTPUT_SLOT);

        int slotLimit =
                inventory.getSlotLimit(OUTPUT_SLOT);

        // 결과물 슬롯이 비어 있는 경우.
        if (output.isEmpty()) {

            return result.getCount() <= Math.min(
                    slotLimit,
                    result.getMaxStackSize()
            );
        }

        // 기존 결과물과 동일한 아이템인지 확인.
        if (!ItemStack.isSameItemSameComponents(
                output,
                result
        )) {

            return false;
        }

        int maxCount = Math.min(
                slotLimit,
                output.getMaxStackSize()
        );

        return output.getCount()
                + result.getCount()
                <= maxCount;
    }

    // ==================================================
    // 제작 완료
    // ==================================================

    private void finishCraft(
            FertilizerMixerRecipe recipe,
            int[] ingredientSlots
    ) {

        List<ItemStack> ingredients =
                recipe.ingredients();

        // 레시피에 정의된 수량만큼 재료 소비.
        for (int i = 0;
             i < ingredients.size();
             i++) {

            inventory.extractItem(
                    ingredientSlots[i],
                    ingredients.get(i).getCount(),
                    false
            );
        }

        ItemStack result =
                recipe.result();

        ItemStack output =
                inventory.getStackInSlot(OUTPUT_SLOT);

        // 결과물 슬롯에 제작품 추가.
        if (output.isEmpty()) {

            inventory.setStackInSlot(
                    OUTPUT_SLOT,
                    result.copy()
            );

        } else {

            ItemStack newOutput =
                    output.copy();

            newOutput.grow(
                    result.getCount()
            );

            inventory.setStackInSlot(
                    OUTPUT_SLOT,
                    newOutput
            );
        }

        setChanged();
    }

    // ==================================================
    // 제작 진행도
    // ==================================================

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return CRAFT_TIME;
    }

    public void setProgress(int progress) {

        int clamped = Mth.clamp(
                progress,
                0,
                CRAFT_TIME
        );

        if (this.progress != clamped) {

            this.progress = clamped;

            setChanged();
        }
    }

    // ==================================================
    // 농부 사용 권한
    // ==================================================

    public static boolean canUse(Player player) {

        return player instanceof ServerPlayer
                && !(player instanceof FakePlayer)
                && !player.isSpectator()
                && player.getTags().contains(
                        REQUIRED_SKILL_TAG
                );
    }

    // ==================================================
    // 공통 레시피 기반 재료 검사
    // ==================================================

    public static boolean isInputItem(ItemStack stack) {

        return FertilizerMixerRecipe.isValidInput(
                stack
        );
    }

    // ==================================================
    // 자동화 상태
    // ==================================================

    public boolean isAutomationEnabled() {

        return automationEnabled;
    }

    public void setAutomationEnabled(boolean enabled) {

        if (level == null
                || level.isClientSide
                || isRemoved()) {

            return;
        }

        if (automationEnabled == enabled) {

            return;
        }

        automationEnabled = enabled;

        setChanged();

        // 외부 설비의 Capability 캐시 갱신.
        level.invalidateCapabilities(worldPosition);
    }

    // ==================================================
    // 외부 아이템 접근 권한
    // ==================================================

    private boolean canExternalAccess() {

        return automationEnabled
                && level != null
                && !level.isClientSide
                && !isRemoved();
    }

    // ==================================================
    // 외부 아이템 입출력 Capability
    // ==================================================

    private final IItemHandler automationItemHandler =
            new IItemHandler() {

                @Override
                public int getSlots() {

                    return TOTAL_SLOT_COUNT;
                }

                @Override
                public ItemStack getStackInSlot(int slot) {

                    if (!canExternalAccess()
                            || slot < 0
                            || slot >= TOTAL_SLOT_COUNT) {

                        return ItemStack.EMPTY;
                    }

                    return inventory
                            .getStackInSlot(slot)
                            .copy();
                }

                @Override
                public ItemStack insertItem(
                        int slot,
                        ItemStack stack,
                        boolean simulate
                ) {

                    // 재료 슬롯에만 투입 가능.
                    if (!canExternalAccess()
                            || slot < 0
                            || slot >= INPUT_SLOT_COUNT
                            || !isInputItem(stack)) {

                        return stack;
                    }

                    return inventory.insertItem(
                            slot,
                            stack,
                            simulate
                    );
                }

                @Override
                public ItemStack extractItem(
                        int slot,
                        int amount,
                        boolean simulate
                ) {

                    // 결과물 슬롯에서만 추출 가능.
                    if (!canExternalAccess()
                            || slot != OUTPUT_SLOT
                            || amount <= 0) {

                        return ItemStack.EMPTY;
                    }

                    return inventory.extractItem(
                            slot,
                            amount,
                            simulate
                    );
                }

                @Override
                public int getSlotLimit(int slot) {

                    if (!canExternalAccess()
                            || slot < 0
                            || slot >= TOTAL_SLOT_COUNT) {

                        return 0;
                    }

                    return inventory.getSlotLimit(slot);
                }

                @Override
                public boolean isItemValid(
                        int slot,
                        ItemStack stack
                ) {

                    return canExternalAccess()
                            && slot >= 0
                            && slot < INPUT_SLOT_COUNT
                            && isInputItem(stack);
                }
            };

    public IItemHandler getAutomationItemHandler() {

        if (!canExternalAccess()) {

            return null;
        }

        return automationItemHandler;
    }

    // ==================================================
    // 블록 철거 시 내부 아이템 드롭
    // ==================================================

    public void dropInventory() {

        if (level == null
                || level.isClientSide) {

            return;
        }

        for (int slot = 0;
             slot < inventory.getSlots();
             slot++) {

            ItemStack stack =
                    inventory.getStackInSlot(slot).copy();

            if (stack.isEmpty()) {

                continue;
            }

            inventory.setStackInSlot(
                    slot,
                    ItemStack.EMPTY
            );

            Containers.dropItemStack(
                    level,
                    worldPosition.getX(),
                    worldPosition.getY(),
                    worldPosition.getZ(),
                    stack
            );
        }

        setChanged();
    }

    // ==================================================
    // NBT 저장
    // ==================================================

    @Override
    protected void saveAdditional(
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {

        super.saveAdditional(tag, registries);

        tag.putInt(
                "Energy",
                energy
        );

        tag.putInt(
                "Progress",
                progress
        );

        tag.putBoolean(
                "AutomationEnabled",
                automationEnabled
        );

        tag.put(
                "Inventory",
                inventory.serializeNBT(registries)
        );
    }

    // ==================================================
    // NBT 불러오기
    // ==================================================

    @Override
    protected void loadAdditional(
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {

        super.loadAdditional(tag, registries);

        energy = Mth.clamp(
                tag.getInt("Energy"),
                0,
                MAX_ENERGY
        );

        progress = Mth.clamp(
                tag.getInt("Progress"),
                0,
                CRAFT_TIME
        );

        boolean previousAutomationState =
                automationEnabled;

        automationEnabled =
                tag.getBoolean("AutomationEnabled");

        if (previousAutomationState != automationEnabled
                && level != null
                && !level.isClientSide) {

            level.invalidateCapabilities(worldPosition);
        }

        if (tag.contains(
                "Inventory",
                Tag.TAG_COMPOUND
        )) {

            inventory.deserializeNBT(
                    registries,
                    tag.getCompound("Inventory")
            );

            if (inventory.getSlots()
                    != TOTAL_SLOT_COUNT) {

                inventory.setSize(TOTAL_SLOT_COUNT);
            }

        } else {

            inventory.setSize(TOTAL_SLOT_COUNT);
        }
    }
}