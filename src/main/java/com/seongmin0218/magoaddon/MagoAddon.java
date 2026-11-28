package com.seongmin0218.magoaddon;

import com.mojang.logging.LogUtils;

import com.seongmin0218.magoaddon.network.MagoNetworking;
import com.seongmin0218.magoaddon.registry.MagoBlocks;
import com.seongmin0218.magoaddon.registry.MagoItems;
import com.seongmin0218.magoaddon.registry.MagoEntities;
import com.seongmin0218.magoaddon.registry.MagoBlockEntities;
import com.seongmin0218.magoaddon.registry.MagoCapabilities;
import com.seongmin0218.magoaddon.spell.MagoSpells;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import com.seongmin0218.magoaddon.registry.MagoMenus;

import org.slf4j.Logger;

@Mod(MagoAddon.MOD_ID)
public class MagoAddon {

    public static final String MOD_ID = "magoaddon";

    public static final Logger LOGGER =
            LogUtils.getLogger();

    public MagoAddon(
            IEventBus modEventBus,
            ModContainer modContainer
    ) {

        // 블록 및 아이템
        MagoBlocks.register(modEventBus);
        MagoItems.register(modEventBus);

        // BlockEntity
        MagoBlockEntities.register(modEventBus);

        // Menu
        MagoMenus.register(modEventBus);

        // FE 및 기계 Capability
        modEventBus.addListener(
                MagoCapabilities::register
        );

        // 기존 스펠 및 엔티티
        MagoSpells.register(modEventBus);
        MagoEntities.register(modEventBus);

        // 기존 네트워크
        modEventBus.addListener(
                MagoNetworking::register
        );

        LOGGER.info("Mago Addon loaded.");
    }
}