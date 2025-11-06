package com.tharidia.mixin;

import com.tharidia.Config;
import com.tharidia.LobbyChannelStub;
import net.minecraft.network.protocol.Packet;
import net.neoforged.neoforge.network.configuration.CheckFeatureFlags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Mixin to bypass feature flags validation.
 * Allows clients with different feature flags to connect.
 */
@Mixin(value = CheckFeatureFlags.class, remap = false)
public abstract class CheckFeatureFlagsMixin {

    /**
     * Bypasses feature flags check and immediately completes the task.
     */
    @Inject(
        method = "start",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void onStart(Consumer<Packet<?>> packetSender, CallbackInfo ci) {
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return;
        }

        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LobbyChannelStub.LOGGER.info("Bypassing feature flags validation");
        }

        // Complete the task immediately
        ((CheckFeatureFlags)(Object)this).listener().finishCurrentTask(CheckFeatureFlags.TYPE);
        ci.cancel();
    }
}
