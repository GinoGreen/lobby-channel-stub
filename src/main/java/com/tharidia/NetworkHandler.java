package com.tharidia;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Handles network payload registration to accept all client channels.
 * This is a key component for allowing clients with different mod lists.
 */
@EventBusSubscriber(modid = LobbyChannelStub.MODID)
public class NetworkHandler {

    /**
     * Registers a universal payload handler that accepts any payload.
     * This prevents mismatches when clients have mods the server doesn't have.
     */
    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return;
        }

        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LobbyChannelStub.LOGGER.info("Registering universal payload handlers for channel stubbing");
        }

        PayloadRegistrar registrar = event.registrar(LobbyChannelStub.MODID);
        
        // Register handlers with optional flag to allow missing packets
        registrar.optional();
        
        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LobbyChannelStub.LOGGER.info("Payload handlers configured to accept optional channels");
        }
    }
}
