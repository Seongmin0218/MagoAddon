package com.seongmin0218.magoaddon.registry;

import com.seongmin0218.magoaddon.MagoAddon;
import com.seongmin0218.magoaddon.block.FertilizerMixerBlock;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MagoBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MagoAddon.MOD_ID);

    public static final DeferredBlock<FertilizerMixerBlock>
            FERTILIZER_MIXER = BLOCKS.register(
                    "fertilizer_mixer",
                    () -> new FertilizerMixerBlock(
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(3.5F, 6.0F)
                                    .sound(SoundType.METAL)
                                    .requiresCorrectToolForDrops()
                    )
            );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private MagoBlocks() {
    }
}