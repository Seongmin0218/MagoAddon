package com.seongmin0218.magoaddon.registry;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class MagoCapabilities {

    public static void register(
            RegisterCapabilitiesEvent event
    ) {

        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                MagoBlockEntities.FERTILIZER_MIXER.get(),
                (blockEntity, side) ->
                        blockEntity.getEnergyStorage()
        );

        // 아이템 Capability는 아직 등록하지 않음.
        // 이후 농부의 자동화 ON/OFF 기능과 함께 등록.
    }

    private MagoCapabilities() {
    }
}