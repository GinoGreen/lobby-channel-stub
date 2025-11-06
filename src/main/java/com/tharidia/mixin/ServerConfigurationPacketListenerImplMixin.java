package com.tharidia.mixin;

import com.tharidia.Config;
import com.tharidia.LobbyChannelStub;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.network.config.SynchronizeRegistriesTask;
import net.neoforged.neoforge.network.configuration.RegistryDataMapNegotiation;
import net.neoforged.neoforge.network.configuration.SyncRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * Mixin to handle custom payload packets during configuration.
 * This allows bypassing NeoForge version checks.
 */
@Mixin(ServerConfigurationPacketListenerImpl.class)
public abstract class ServerConfigurationPacketListenerImplMixin {

    @Shadow
    @Nullable
    private ConfigurationTask currentTask;

    @Shadow
    public abstract void finishCurrentTask(ConfigurationTask.Type taskType);

    /**
     * Logs custom payload handling for debugging purposes.
     * Does NOT cancel processing - just monitors it.
     */
    @Inject(
        method = "handleCustomPayload",
        at = @At("HEAD")
    )
    private void onHandleCustomPayload(ServerboundCustomPayloadPacket packet, CallbackInfo ci) {
        // Only log if debugging is enabled
        if (!Config.LOG_CHANNEL_VERIFICATION.get()) {
            return;
        }

        // Log the payload for debugging
        String payloadId = packet.payload().type().id().toString();
        LobbyChannelStub.LOGGER.debug("Processing custom payload: {}", payloadId);
        
        // Just log NeoForge payloads, don't interfere
        if (payloadId.contains("neoforge") || payloadId.contains("forge")) {
            LobbyChannelStub.LOGGER.info("Allowing NeoForge network payload: {}", payloadId);
        }
    }

    /**
     * Intercepts task start to skip registry synchronization tasks.
     */
    @Inject(
        method = "startNextTask",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ConfigurationTask;start(Ljava/util/function/Consumer;)V"),
        cancellable = true
    )
    private void onStartTask(CallbackInfo ci) {
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return;
        }

        if (currentTask == null) {
            return;
        }

        LobbyChannelStub.LOGGER.warn("=== Starting task: {} ===", currentTask.type());

        // ALLOW vanilla registry sync - it's REQUIRED for dimension_type, biome, etc.
        // Without this, the client cannot decode the login packet
        // Tag conflicts must be handled differently (client-side mod or ask users to remove incompatible mods)
        
        // Skip registry data map negotiation (causes issues with modded data)
        if (currentTask.type().equals(RegistryDataMapNegotiation.TYPE)) {
            LobbyChannelStub.LOGGER.info("Bypassing RegistryDataMapNegotiation task");
            finishCurrentTask(RegistryDataMapNegotiation.TYPE);
            ci.cancel();
            return;
        }
        
        // Skip NeoForge modded registry sync if present
        if (currentTask.type().equals(SyncRegistries.TYPE)) {
            LobbyChannelStub.LOGGER.info("Bypassing NeoForge SyncRegistries task");
            finishCurrentTask(SyncRegistries.TYPE);
            ci.cancel();
        }
    }
}
