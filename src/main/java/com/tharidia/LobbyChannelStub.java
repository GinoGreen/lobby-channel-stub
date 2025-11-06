package com.tharidia;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.util.List;

/**
 * LobbyChannelStub - A server-side mod for Minecraft 1.21.1 NeoForge
 * 
 * Purpose: Allows players to connect to a lobby/queue server even if they have
 * different mods installed compared to the server. This is useful for creating
 * a lightweight lobby server without needing to install all mods from the main server.
 * 
 * Use case: When your main server is full, players can wait in the lobby server
 * which only needs basic functionality (e.g., parkour), without requiring all
 * the heavy mods from the main server.
 * 
 * Configuration: Edit config/lobbychannelstub-common.toml to:
 * - Enable/disable channel stubbing
 * - Configure which mod IDs to accept (use "*" for all mods)
 * - Enable debugging logs
 */
@Mod(LobbyChannelStub.MODID)
public class LobbyChannelStub {
    // Mod ID - must match the entry in META-INF/neoforge.mods.toml
    public static final String MODID = "lobbychannelstub";
    
    // Logger for debugging and info messages
    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Constructor - sets up event listeners
     */
    public LobbyChannelStub(IEventBus modEventBus, ModContainer modContainer) {
        // Register configuration
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        
        // Register setup event
        modEventBus.addListener(this::commonSetup);
        
        // Register server events
        NeoForge.EVENT_BUS.register(this);
    }

    /**
     * Common setup - runs during mod initialization
     */
    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("LobbyChannelStub initialized!");
        
        if (Config.ENABLE_CHANNEL_STUB.get()) {
            LOGGER.info("Channel stubbing is ENABLED");
            
            List<? extends String> blacklist = Config.CLIENT_MOD_BLACKLIST.get();
            if (blacklist.isEmpty()) {
                LOGGER.warn("Client mod blacklist is EMPTY - no mods will be bypassed!");
                LOGGER.warn("Add mod IDs to 'clientModBlacklist' in config to bypass specific mods");
            } else {
                LOGGER.info("Bypassing compatibility checks for {} client mod(s): {}", blacklist.size(), blacklist);
            }
        } else {
            LOGGER.info("Channel stubbing is DISABLED - standard mod verification will apply");
        }
    }

    /**
     * Server starting event
     */
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("LobbyChannelStub active on server");
        
        if (Config.LOG_CHANNEL_VERIFICATION.get()) {
            LOGGER.info("Debug logging enabled - channel verification attempts will be logged");
        }
    }

    /**
     * Check if a mod ID is in the client mod blacklist.
     * Used by mixins to determine if compatibility checks should be bypassed.
     * 
     * @param modId The mod ID to check
     * @return true if the mod is blacklisted (should bypass checks), false otherwise
     */
    public static boolean isModBlacklisted(String modId) {
        if (!Config.ENABLE_CHANNEL_STUB.get()) {
            return false; // Feature disabled, don't bypass anything
        }
        
        List<? extends String> blacklist = Config.CLIENT_MOD_BLACKLIST.get();
        return blacklist.contains(modId.toLowerCase());
    }
}
