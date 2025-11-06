package com.tharidia.mixin;

import com.tharidia.LobbyChannelStub;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Mixin plugin to disable mixins from blacklisted mods.
 * This runs BEFORE mod initialization, so we read from a properties file.
 */
public class LobbyMixinPlugin implements IMixinConfigPlugin {
    
    private static final String BLACKLIST_PROPERTY = "lobbychannelstub.mixin.blacklist";
    private static final String CONFIG_FILE = "config/lobbychannelstub-common.toml";
    
    private final Set<String> blacklistedMods = new HashSet<>();
    private boolean pluginEnabled = true;
    
    @Override
    public void onLoad(String mixinPackage) {
        LobbyChannelStub.LOGGER.info("[LobbyChannelStub] Loading mixin plugin...");
        
        // Method 1: Read from system property
        String sysProp = System.getProperty(BLACKLIST_PROPERTY);
        if (sysProp != null && !sysProp.isEmpty()) {
            String[] mods = sysProp.split(",");
            Collections.addAll(blacklistedMods, mods);
            LobbyChannelStub.LOGGER.info("[LobbyChannelStub] Loaded blacklist from system property: " + blacklistedMods);
        }
        
        // Method 2: Try to read from config file (may not exist yet)
        loadFromConfigFile();
        
        // Method 3: Read from environment variable
        String envVar = System.getenv("LOBBYCHANNELSTUB_BLACKLIST");
        if (envVar != null && !envVar.isEmpty()) {
            String[] mods = envVar.split(",");
            Collections.addAll(blacklistedMods, mods);
            LobbyChannelStub.LOGGER.info("[LobbyChannelStub] Loaded blacklist from environment: " + blacklistedMods);
        }
        
        if (!blacklistedMods.isEmpty()) {
            LobbyChannelStub.LOGGER.info("[LobbyChannelStub] Mixin blacklist active: " + blacklistedMods);
        }
    }
    
    /**
     * Attempts to read blacklist from the config file.
     * This is a best-effort attempt since the file may not exist during early loading.
     */
    private void loadFromConfigFile() {
        try {
            Path configPath = Paths.get(CONFIG_FILE);
            File configFile = configPath.toFile();
            
            if (configFile.exists()) {
                Properties props = new Properties();
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    // Read the TOML file and extract clientModBlacklist and blockBlacklistedMixins
                    // Note: This is a simple parser, not a full TOML parser
                    Scanner scanner = new Scanner(fis);
                    while (scanner.hasNextLine()) {
                        String line = scanner.nextLine().trim();
                        
                        // Check if mixin blocking is enabled
                        if (line.startsWith("blockBlacklistedMixins")) {
                            if (line.contains("false")) {
                                pluginEnabled = false;
                                LobbyChannelStub.LOGGER.info("[LobbyChannelStub] Mixin blocking disabled in config");
                            }
                        }
                        
                        // Extract blacklist
                        if (line.startsWith("clientModBlacklist")) {
                            // Extract list: clientModBlacklist = ["mod1", "mod2"]
                            int start = line.indexOf('[');
                            int end = line.indexOf(']');
                            if (start >= 0 && end > start) {
                                String listContent = line.substring(start + 1, end);
                                String[] entries = listContent.split(",");
                                for (String entry : entries) {
                                    String modId = entry.trim().replaceAll("[\"'\\s]", "");
                                    if (!modId.isEmpty() && !modId.equals("#")) {
                                        blacklistedMods.add(modId);
                                    }
                                }
                            }
                        }
                    }
                    scanner.close();
                    
                    if (!blacklistedMods.isEmpty()) {
                        LobbyChannelStub.LOGGER.info("[LobbyChannelStub] Loaded blacklist from config file: " + blacklistedMods);
                    }
                }
            }
        } catch (IOException e) {
            // Config file not available yet, skip silently
        }
    }
    
    @Override
    public String getRefMapperConfig() {
        return null;
    }
    
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!pluginEnabled) {
            return true; // Mixin blocking disabled
        }
        
        if (blacklistedMods.isEmpty()) {
            return true; // No blacklist configured
        }
        
        // Extract mod ID from mixin package name
        // Example: "io.socol.betterthirdperson.mixin.CameraMixin" -> "betterthirdperson"
        String modId = extractModIdFromMixin(mixinClassName);
        
        if (modId != null && blacklistedMods.contains(modId)) {
            LobbyChannelStub.LOGGER.info("[LobbyChannelStub] ❌ BLOCKED mixin: " + mixinClassName + " (mod: " + modId + ")");
            return false; // Block this mixin
        }
        
        // Optional: verbose logging for debugging
        if (System.getProperty("lobbychannelstub.debug") != null && modId != null) {
            LobbyChannelStub.LOGGER.info("[LobbyChannelStub] ✓ Allowed mixin: " + mixinClassName + " (mod: " + modId + ")");
        }
        
        return true; // Allow this mixin
    }
    
    /**
     * Extracts the mod ID from a mixin class name.
     * Uses common patterns in mixin package naming.
     */
    private String extractModIdFromMixin(String mixinClassName) {
        // Common patterns:
        // 1. io.socol.betterthirdperson.mixin.CameraMixin -> betterthirdperson
        // 2. com.momosoftworks.coldsweat.mixin.MixinAfterLevelRender -> coldsweat
        // 3. net.spell_engine.mixin.client.MinecraftClientMixin -> spell_engine
        // 4. dev.architectury.mixin.forge.MixinMinecraft -> architectury
        // 5. virtuoel.pehkui.mixin.client.CameraMixin -> pehkui
        // 6. traben.entity_model_features.mixin.mixins.MixinGameRenderer -> entity_model_features
        
        String[] parts = mixinClassName.split("\\.");
        
        // Strategy 1: Look for "mixin" package and get the part before it
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("mixin") || parts[i].equals("mixins")) {
                if (i > 0) {
                    String candidate = parts[i - 1];
                    // Filter out common author/organization names that aren't mod IDs
                    if (!isCommonPackagePrefix(candidate)) {
                        return candidate;
                    }
                }
            }
        }
        
        // Strategy 2: Look for underscored package names (common in mod IDs)
        for (String part : parts) {
            if (part.contains("_") && !part.equals("mixin") && !part.equals("mixins")) {
                return part;
            }
        }
        
        // Strategy 3: Try to guess from package structure
        // Usually: com/net/org.<author>.<modid>.mixin.*
        if (parts.length >= 3) {
            // Skip common TLDs and get the next component
            int startIndex = isCommonTLD(parts[0]) ? 2 : 1;
            if (startIndex < parts.length) {
                return parts[startIndex];
            }
        }
        
        return null;
    }
    
    /**
     * Checks if a package component is a common top-level domain.
     */
    private boolean isCommonTLD(String component) {
        return component.equals("com") || component.equals("net") || 
               component.equals("org") || component.equals("io") || 
               component.equals("dev") || component.equals("me");
    }
    
    /**
     * Checks if a package component is a common author/organization name (not a mod ID).
     */
    private boolean isCommonPackagePrefix(String component) {
        // Common prefixes that are not mod IDs
        return component.equals("common") || component.equals("client") || 
               component.equals("server") || component.equals("forge") || 
               component.equals("fabric") || component.equals("neoforge");
    }
    
    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
        // No action needed
    }
    
    @Override
    public List<String> getMixins() {
        return null; // No additional mixins to add
    }
    
    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // No action needed before mixin application
    }
    
    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // No action needed after mixin application
    }
}
