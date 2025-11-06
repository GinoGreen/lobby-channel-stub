package com.tharidia.mixin;

import com.tharidia.Config;
import com.tharidia.LobbyChannelStub;
import net.neoforged.neoforge.network.negotiation.NegotiableNetworkComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

/**
 * Mixin to selectively bypass network negotiation for blacklisted mods.
 * Only mods in the clientModBlacklist will have their checks bypassed.
 */
@Mixin(value = net.neoforged.neoforge.network.negotiation.NetworkComponentNegotiator.class, remap = false)
public class NetworkComponentNegotiatorMixin {

    /**
     * Modifies the server component list to remove blacklisted mods before negotiation.
     */
    @ModifyVariable(
        method = "negotiate",
        at = @At("HEAD"),
        ordinal = 0,
        argsOnly = true,
        remap = false
    )
    private static List<NegotiableNetworkComponent> modifyServerComponents(List<NegotiableNetworkComponent> server) {
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return server;
        }

        List<? extends String> blacklist = Config.CLIENT_MOD_BLACKLIST.get();
        if (blacklist.isEmpty()) {
            return server;
        }

        // Create modifiable copy
        List<NegotiableNetworkComponent> filtered = new ArrayList<>(server);
        int sizeBefore = filtered.size();

        // Remove blacklisted components
        filtered.removeIf(component -> {
            String modId = component.id().getNamespace();
            boolean isBlacklisted = LobbyChannelStub.isModBlacklisted(modId);
            if (isBlacklisted && Config.LOG_CHANNEL_VERIFICATION.get()) {
                LobbyChannelStub.LOGGER.debug("Removing server component: {} ({})", modId, component.id());
            }
            return isBlacklisted;
        });

        if (Config.LOG_CHANNEL_VERIFICATION.get() && filtered.size() != sizeBefore) {
            LobbyChannelStub.LOGGER.info("Filtered {} server components from blacklisted mods", sizeBefore - filtered.size());
        }

        return filtered;
    }

    /**
     * Modifies the client component list to remove blacklisted mods before negotiation.
     */
    @ModifyVariable(
        method = "negotiate",
        at = @At("HEAD"),
        ordinal = 1,
        argsOnly = true,
        remap = false
    )
    private static List<NegotiableNetworkComponent> modifyClientComponents(List<NegotiableNetworkComponent> client) {
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return client;
        }

        List<? extends String> blacklist = Config.CLIENT_MOD_BLACKLIST.get();
        if (blacklist.isEmpty()) {
            return client;
        }

        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LobbyChannelStub.LOGGER.info("Filtering network negotiation with blacklist");
            LobbyChannelStub.LOGGER.info("  Client components: {}", client.size());
            LobbyChannelStub.LOGGER.info("  Blacklisted mods: {}", blacklist);
        }

        // Create modifiable copy
        List<NegotiableNetworkComponent> filtered = new ArrayList<>(client);
        int sizeBefore = filtered.size();

        // Remove blacklisted components
        filtered.removeIf(component -> {
            String modId = component.id().getNamespace();
            boolean isBlacklisted = LobbyChannelStub.isModBlacklisted(modId);
            if (isBlacklisted && Config.LOG_CHANNEL_VERIFICATION.get()) {
                LobbyChannelStub.LOGGER.debug("Removing client component: {} ({})", modId, component.id());
            }
            return isBlacklisted;
        });

        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LobbyChannelStub.LOGGER.info("Filtered {} client components from blacklisted mods", sizeBefore - filtered.size());
        }

        return filtered;
    }
}
