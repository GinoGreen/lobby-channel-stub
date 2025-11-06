package com.tharidia.mixin;

import com.tharidia.Config;
import com.tharidia.LobbyChannelStub;
import net.neoforged.neoforge.network.payload.FrozenRegistryPayload;
import net.neoforged.neoforge.registries.RegistryManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

/**
 * Mixin to prevent registry data packets from being generated.
 * This avoids tag/registry conflicts when client has different mods.
 */
@Mixin(value = RegistryManager.class, remap = false)
public class RegistryManagerMixin {

    /**
     * Intercepts registry packet generation and returns empty list.
     * This prevents sending registry data that would cause conflicts.
     */
    @Inject(
        method = "generateRegistryPackets",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private static void onGenerateRegistryPackets(boolean isLocal, CallbackInfoReturnable<List<FrozenRegistryPayload>> cir) {
        // ALWAYS log to see if mixin is executing
        LobbyChannelStub.LOGGER.warn("=== RegistryManagerMixin.onGenerateRegistryPackets() CALLED (isLocal={}) ===", isLocal);
        
        // DON'T intercept if isLocal=true (singleplayer/LAN)
        if (isLocal) {
            LobbyChannelStub.LOGGER.info("Local connection - allowing normal registry generation");
            return;
        }
        
        // Check if channel stubbing is enabled
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            LobbyChannelStub.LOGGER.warn("Channel stubbing DISABLED - generating normal registry packets");
            return;
        }

        LobbyChannelStub.LOGGER.info("MIXIN DISABLED - Registry sync is handled by vanilla task bypass");
        // DON'T block registry generation! Let vanilla handle it
        // The vanilla SynchronizeRegistriesTask will send what's needed
        // We only bypass the NeoForge modded registry tasks
    }
}
