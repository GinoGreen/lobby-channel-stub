package com.tharidia.mixin;

import com.tharidia.Config;
import com.tharidia.LobbyChannelStub;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to intercept disconnections during configuration phase.
 * This prevents the server from kicking clients with different mod lists.
 */
@Mixin(Connection.class)
public class ConnectionMixin {

    /**
     * Intercepts the disconnect method to prevent disconnections
     * when they are related to mod/channel mismatches.
     * 
     * NOTE: This is a global bypass - it blocks ALL mod-related disconnects.
     * The blacklist filtering happens at the component negotiation level.
     */
    @Inject(
        method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onDisconnect(DisconnectionDetails disconnectionDetails, CallbackInfo ci) {
        // Check if channel stubbing is enabled
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return;
        }

        // Only act if blacklist is not empty
        if (Config.CLIENT_MOD_BLACKLIST.get().isEmpty()) {
            return;
        }

        // Get the disconnection reason
        String reason = disconnectionDetails.reason().getString();
        
        LobbyChannelStub.LOGGER.warn("=== DISCONNECT ATTEMPT DETECTED ===");
        LobbyChannelStub.LOGGER.warn("Reason: {}", reason);
        
        // Check if it's a NeoForge/mod/channel-related disconnection
        String lowerCaseReason = reason.toLowerCase();
        if (lowerCaseReason.contains("neoforge") || 
            lowerCaseReason.contains("incompatible") ||
            lowerCaseReason.contains("channel") || 
            lowerCaseReason.contains("mismatch") ||
            lowerCaseReason.contains("mod") ||
            lowerCaseReason.contains("forge")) {
            
            LobbyChannelStub.LOGGER.warn(">>> BLOCKING THIS DISCONNECTION <<<");
            LobbyChannelStub.LOGGER.warn(">>> Client will be allowed to connect <<<");
            LobbyChannelStub.LOGGER.warn(">>> Original reason: {} <<<", reason);
            
            // Cancel the disconnection
            ci.cancel();
        } else {
            LobbyChannelStub.LOGGER.warn("Allowing disconnect (not mod-related): {}", reason);
        }
    }
}
