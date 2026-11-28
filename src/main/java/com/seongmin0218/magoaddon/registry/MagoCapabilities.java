package com.seongmin0218.magoaddon.registry;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class MagoCapabilities {

    public static void register(
            RegisterCapabilitiesEvent event
    ) {

        // ==================================================
        // FE 전력 공급
        // ==================================================

        event.registerBlockEntity(

                Capabilities.EnergyStorage.BLOCK,

                MagoBlockEntities.FERTILIZER_MIXER.get(),

                (blockEntity, side) ->
                        blockEntity.getEnergyStorage()
        );

        // ==================================================
        // 외부 아이템 입출력
        // ==================================================

        event.registerBlockEntity(

                Capabilities.ItemHandler.BLOCK,

                MagoBlockEntities.FERTILIZER_MIXER.get(),

                (blockEntity, side) ->
                        blockEntity.getAutomationItemHandler()
        );
    }

    private MagoCapabilities() {
    }
}