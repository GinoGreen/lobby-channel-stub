package com.tharidia.mixin;

import com.tharidia.Config;
import com.tharidia.LobbyChannelStub;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.configuration.SyncRegistries;
import net.neoforged.neoforge.network.payload.FrozenRegistrySyncCompletedPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Mixin to handle registry synchronization configuration task.
 * This allows bypassing strict mod list checks during the configuration phase.
 */
@Mixin(value = SyncRegistries.class, remap = false)
public class SyncRegistriesMixin {

    /**
     * Intercepts the registry sync to prevent disconnection when mod lists differ.
     * Sends only the completion packet without actual registry data.
     */
    @Inject(
        method = "run",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void onRun(Consumer<CustomPacketPayload> sender, CallbackInfo ci) {
        // ALWAYS log to see if mixin is executing
        LobbyChannelStub.LOGGER.warn("=== SyncRegistriesMixin.onRun() CALLED ===");
        
        // Check if channel stubbing is enabled
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            LobbyChannelStub.LOGGER.warn("Channel stubbing DISABLED - allowing normal sync");
            return;
        }

        LobbyChannelStub.LOGGER.info("Bypassing registry synchronization - sending completion packet only");

        // Send only the completion packet, skip all registry data
        sender.accept(FrozenRegistrySyncCompletedPayload.INSTANCE);
        ci.cancel();
    }
}
