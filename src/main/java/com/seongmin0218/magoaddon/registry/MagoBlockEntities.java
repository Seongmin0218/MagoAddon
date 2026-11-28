package com.seongmin0218.magoaddon.registry;

import com.seongmin0218.magoaddon.MagoAddon;
import com.seongmin0218.magoaddon.blockentity.FertilizerMixerBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MagoBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>>
            BLOCK_ENTITY_TYPES = DeferredRegister.create(
                    Registries.BLOCK_ENTITY_TYPE,
                    MagoAddon.MOD_ID
            );

    public static final DeferredHolder<
            BlockEntityType<?>,
            BlockEntityType<FertilizerMixerBlockEntity>>
            FERTILIZER_MIXER = BLOCK_ENTITY_TYPES.register(
                    "fertilizer_mixer",
                    () -> BlockEntityType.Builder.of(
                            FertilizerMixerBlockEntity::new,
                            MagoBlocks.FERTILIZER_MIXER.get()
                    ).build(null)
            );

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }

    private MagoBlockEntities() {
    }
}