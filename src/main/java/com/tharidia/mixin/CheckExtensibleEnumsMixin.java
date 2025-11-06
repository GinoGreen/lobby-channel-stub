package com.tharidia.mixin;

import com.tharidia.Config;
import com.tharidia.LobbyChannelStub;
import net.minecraft.network.protocol.Packet;
import net.neoforged.neoforge.network.configuration.CheckExtensibleEnums;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Mixin to bypass extensible enum validation.
 * Allows clients with different extensible enum values to connect.
 */
@Mixin(value = CheckExtensibleEnums.class, remap = false)
public abstract class CheckExtensibleEnumsMixin {

    /**
     * Bypasses extensible enum check and immediately completes the task.
     * This prevents disconnection when client/server have different enum extensions.
     */
    @Inject(
        method = "start",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void onStart(Consumer<Packet<?>> packetSender, CallbackInfo ci) {
        // Check if channel stubbing is enabled
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return;
        }

        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LobbyChannelStub.LOGGER.info("Bypassing extensible enum validation");
        }

        // Complete the task immediately without validation
        // Access listener through the record accessor
        ((CheckExtensibleEnums)(Object)this).listener().finishCurrentTask(CheckExtensibleEnums.TYPE);
        ci.cancel();
    }
}
