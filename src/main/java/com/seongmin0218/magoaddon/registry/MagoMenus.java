package com.seongmin0218.magoaddon.registry;

import com.seongmin0218.magoaddon.MagoAddon;
import com.seongmin0218.magoaddon.menu.FertilizerMixerMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MagoMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(
                    Registries.MENU,
                    MagoAddon.MOD_ID
            );

    public static final DeferredHolder<
            MenuType<?>,
            MenuType<FertilizerMixerMenu>>
            FERTILIZER_MIXER = MENUS.register(
                    "fertilizer_mixer",
                    () -> new MenuType<>(
                            FertilizerMixerMenu::new,
                            FeatureFlags.DEFAULT_FLAGS
                    )
            );

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    private MagoMenus() {
    }
}