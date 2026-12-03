package dev.propulsionteam.computed;

import dev.propulsionteam.computed.client.MonitorBlockEntityRenderer;
import dev.propulsionteam.computed.client.ProjectorBlockEntityRenderer;
import dev.propulsionteam.computed.content.ComputedRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Computed.MOD_ID, value = Dist.CLIENT)
public final class ComputedClient {
    private ComputedClient() {}

    @SubscribeEvent
    static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ComputedRegistries.MONITOR_BLOCK_ENTITY.get(),
                MonitorBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ComputedRegistries.PROJECTOR_BLOCK_ENTITY.get(),
                ProjectorBlockEntityRenderer::new);
    }
}
