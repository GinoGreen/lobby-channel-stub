package com.tharidia;

import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;

// Configuration for LobbyChannelStub mod
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // Enable or disable the channel stubbing feature
    public static final ModConfigSpec.BooleanValue ENABLE_CHANNEL_STUB = BUILDER
            /**
             * Enable or disable the channel stubbing functionality.
             * When enabled, clients with different mods can connect to the server.
             */
            .comment("Enable or disable the channel stubbing feature")
            .define("enableChannelStub", true);

    /**
     * Blacklist of client-side mod IDs to bypass compatibility checks for.
     * Only these mods will have their checks bypassed.
     * Example: ["diagonalblocks", "watervision", "clienttweaks"]
     */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CLIENT_MOD_BLACKLIST = BUILDER
            .comment(
                "Blacklist of client-side mod IDs to bypass compatibility checks for.",
                "Only these mods will have their checks bypassed.",
                "Example: [\"diagonalblocks\", \"watervision\", \"clienttweaks\"]"
            )
            .defineListAllowEmpty("clientModBlacklist", List.of(), () -> "", Config::validateModId);

    /**
     * Enable detailed logging of channel verification attempts.
     * Useful for debugging connection issues.
     */
    public static final ModConfigSpec.BooleanValue LOG_CHANNEL_VERIFICATION = BUILDER
            .comment("Log channel verification attempts for debugging purposes")
            .define("logChannelVerification", false);

    /**
     * Block mixins from blacklisted client-side mods.
     * This prevents client-side mods from interfering with the game logic.
     * Note: Mixins are loaded early, so changes require a restart.
     */
    public static final ModConfigSpec.BooleanValue BLOCK_BLACKLISTED_MIXINS = BUILDER
            .comment(
                "Block mixins from blacklisted client-side mods.",
                "This prevents client-side mods from interfering with the game logic.",
                "Note: Changes require a restart to take effect.",
                "You can also use system property: -Dlobbychannelstub.mixin.blacklist=mod1,mod2"
            )
            .define("blockBlacklistedMixins", true);

    static final ModConfigSpec SPEC = BUILDER.build();

    // Validates mod ID format
    private static boolean validateModId(final Object obj) {
        if (!(obj instanceof String modId)) {
            return false;
        }
        // Allow wildcard or valid mod ID format (lowercase alphanumeric with underscores)
        return modId.equals("*") || modId.matches("[a-z][a-z0-9_]{1,63}");
    }
}
