package com.seongmin0218.magoaddon.client;

import com.seongmin0218.magoaddon.MagoAddon;
import com.seongmin0218.magoaddon.client.render.RailgunBeamRenderer;
import com.seongmin0218.magoaddon.client.screen.FertilizerMixerScreen;
import com.seongmin0218.magoaddon.registry.MagoEntities;
import com.seongmin0218.magoaddon.registry.MagoMenus;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(
        modid = MagoAddon.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class MagoClientModEvents {

    private MagoClientModEvents() {
    }

    // ==================================================
    // 기존 엔티티 렌더러
    // ==================================================

    @SubscribeEvent
    public static void registerEntityRenderers(
            EntityRenderersEvent.RegisterRenderers event
    ) {

        event.registerEntityRenderer(
                MagoEntities.RAILGUN_BEAM.get(),
                RailgunBeamRenderer::new
        );
    }

    // ==================================================
    // 기계 GUI Screen 등록
    // ==================================================

    @SubscribeEvent
    public static void registerScreens(
            RegisterMenuScreensEvent event
    ) {

        event.register(
                MagoMenus.FERTILIZER_MIXER.get(),
                FertilizerMixerScreen::new
        );
    }
}