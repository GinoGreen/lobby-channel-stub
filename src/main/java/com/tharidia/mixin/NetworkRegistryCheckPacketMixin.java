package com.tharidia.mixin;

import com.tharidia.Config;
import com.tharidia.LobbyChannelStub;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to bypass packet validation checks.
 * Prevents "Payload X may not be sent to client/server" errors.
 */
@Mixin(value = NetworkRegistry.class, remap = false)
public class NetworkRegistryCheckPacketMixin {

    /**
     * Bypasses packet check for server->client packets.
     * Allows sending any payload to clients even if channel is not registered.
     */
    @Inject(
        method = "checkPacket(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/protocol/common/ServerCommonPacketListener;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private static void onCheckPacketServer(Packet<?> packet, ServerCommonPacketListener listener, CallbackInfo ci) {
        // Check if channel stubbing is enabled
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return;
        }

        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LobbyChannelStub.LOGGER.debug("Bypassing packet check for server->client: {}", packet.getClass().getSimpleName());
        }

        // Cancel the check - allow all packets
        ci.cancel();
    }

    /**
     * Bypasses packet check for client->server packets.
     * Allows sending any payload to server even if channel is not registered.
     */
    @Inject(
        method = "checkPacket(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/protocol/common/ClientCommonPacketListener;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private static void onCheckPacketClient(Packet<?> packet, ClientCommonPacketListener listener, CallbackInfo ci) {
        // Check if channel stubbing is enabled
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return;
        }

        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LobbyChannelStub.LOGGER.debug("Bypassing packet check for client->server: {}", packet.getClass().getSimpleName());
        }

        // Cancel the check - allow all packets
        ci.cancel();
    }
}
