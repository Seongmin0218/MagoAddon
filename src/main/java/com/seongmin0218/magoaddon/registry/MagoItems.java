package com.seongmin0218.magoaddon.registry;

import com.seongmin0218.magoaddon.MagoAddon;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.seongmin0218.magoaddon.item.NitrogenFertilizerItem;


public final class MagoItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MagoAddon.MOD_ID);

    public static final DeferredItem<BlockItem>
            FERTILIZER_MIXER = ITEMS.registerSimpleBlockItem(
                    "fertilizer_mixer",
                    MagoBlocks.FERTILIZER_MIXER
            );

    public static final DeferredItem<Item>
            NITROGEN_FERTILIZER = ITEMS.register(
                    "nitrogen_fertilizer",
                    () -> new NitrogenFertilizerItem(
                            new Item.Properties()
                                    .stacksTo(64)
                    )
            );

    public static void register(IEventBus modEventBus) {

        ITEMS.register(modEventBus);

        modEventBus.addListener(
                MagoItems::addCreativeTabContents
        );
    }

    private static void addCreativeTabContents(
            BuildCreativeModeTabContentsEvent event
    ) {

        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(FERTILIZER_MIXER.get());
        }

        if (event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) {
            event.accept(NITROGEN_FERTILIZER.get());
        }
    }

    private MagoItems() {
    }
}