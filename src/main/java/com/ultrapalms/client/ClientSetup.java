package com.ultrapalms.client;

import com.ultrapalms.UltraPalms;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = UltraPalms.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(UltraPalms.CROWN_ENTITY.get(), CrownRenderer::new);
        event.registerBlockEntityRenderer(UltraPalms.FRUIT_ENTITY.get(), FruitRenderer::new);
    }
}
