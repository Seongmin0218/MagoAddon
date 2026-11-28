package com.seongmin0218.magoaddon.blockentity;

import com.seongmin0218.magoaddon.registry.MagoBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

public class FertilizerMixerBlockEntity extends BlockEntity {

    // ==================================================
    // 기계 기본 설정
    // ==================================================

    public static final int MAX_ENERGY = 16000;
    public static final int ENERGY_PER_CRAFT = 2400;
    public static final int CRAFT_TIME = 100;

    public static final int ENERGY_PER_TICK =
            ENERGY_PER_CRAFT / CRAFT_TIME;

    public static final int INPUT_SLOT_COUNT = 4;
    public static final int OUTPUT_SLOT = 4;
    public static final int TOTAL_SLOT_COUNT = 5;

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
                    FertilizerMixerBlockEntity.this.setChanged();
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

                    // 배합기는 전력을 외부로 공급하지 않음.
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
        return amount >= 0 && energy >= amount;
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
    // 자동화 상태
    // ==================================================

    public boolean isAutomationEnabled() {
        return automationEnabled;
    }

    // 자동화 상태 변경 기능은
    // GUI 및 서버 권한 검사 구현 단계에서 추가.

    // ==================================================
    // 블록 철거 시 아이템 드롭
    // ==================================================

    public void dropInventory() {

        if (level == null || level.isClientSide) {
            return;
        }

        for (int slot = 0; slot < inventory.getSlots(); slot++) {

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

        tag.putInt("Energy", energy);

        tag.putInt("Progress", progress);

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

        automationEnabled =
                tag.getBoolean("AutomationEnabled");

        if (tag.contains("Inventory", Tag.TAG_COMPOUND)) {

            inventory.deserializeNBT(
                    registries,
                    tag.getCompound("Inventory")
            );

            if (inventory.getSlots() != TOTAL_SLOT_COUNT) {
                inventory.setSize(TOTAL_SLOT_COUNT);
            }

        } else {

            inventory.setSize(TOTAL_SLOT_COUNT);
        }
    }
}