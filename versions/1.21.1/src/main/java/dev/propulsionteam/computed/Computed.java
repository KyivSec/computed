package dev.propulsionteam.computed;

import dev.propulsionteam.computed.content.ComputedRegistries;
import dev.propulsionteam.computed.network.ComputedNetworking;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Computed.MOD_ID)
public class Computed {

    public static final String MOD_ID = "computed";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public Computed(IEventBus modEventBus) {
        ComputedRegistries.register(modEventBus);
        modEventBus.addListener(ComputedNetworking::register);
        LOGGER.info("Computed loaded");
    }
}
