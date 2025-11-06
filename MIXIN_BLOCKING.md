# Mixin Blocking Feature

## Overview

LobbyChannelStub can now **block mixins** from blacklisted client-side mods. This prevents problematic client-side mods from interfering with game logic and causing crashes.

## How It Works

The `LobbyMixinPlugin` intercepts mixin loading during early game startup and blocks mixins from mods in your blacklist.

## Configuration Methods

### Method 1: Config File (Recommended)

Edit `config/lobbychannelstub-common.toml`:

```toml
# Block mixins from these client-side mods
clientModBlacklist = ["betterthirdperson", "musketmod", "craftedcore"]

# Enable mixin blocking
blockBlacklistedMixins = true
```

**Important:** Changes require a **game restart** to take effect (mixins load before config is fully initialized).

### Method 2: System Property

Use JVM arguments to set the blacklist:

```bash
java -Dlobbychannelstub.mixin.blacklist=betterthirdperson,musketmod,craftedcore -jar server.jar
```

For clients, add to launch options:
```
-Dlobbychannelstub.mixin.blacklist=betterthirdperson,musketmod
```

### Method 3: Environment Variable

Set an environment variable:

```bash
# Linux/Mac
export LOBBYCHANNELSTUB_BLACKLIST="betterthirdperson,musketmod"

# Windows
set LOBBYCHANNELSTUB_BLACKLIST=betterthirdperson,musketmod
```

## Example Usage

### Blocking Problematic Client Mods

If a client connects and crashes with errors like:
```
NullPointerException in betterthirdperson.mixin.CameraMixin
```

Add the mod to the blacklist:

```toml
clientModBlacklist = ["betterthirdperson"]
```

### Common Problematic Mods

Based on crash logs, these mods often cause issues:

- `betterthirdperson` - NPE in camera rendering
- `musketmod` - NPE in MultiPlayerGameMode
- `craftedcore` - NPE in game mode tick
- `spell_engine` - Player interaction issues
- `fallingtrees` - Block breaking interference

## Verification

When the game starts, check the logs for:

```
[LobbyChannelStub] Loading mixin plugin...
[LobbyChannelStub] Loaded blacklist from config file: [betterthirdperson, musketmod]
[LobbyChannelStub] Mixin blacklist active: [betterthirdperson, musketmod]
```

During mixin loading:
```
[LobbyChannelStub] Blocking mixin: io.socol.betterthirdperson.mixin.CameraMixin (mod: betterthirdperson)
```

## How Mod IDs Are Detected

The plugin extracts mod IDs from mixin package names using common patterns:

- `io.socol.betterthirdperson.mixin.CameraMixin` → `betterthirdperson`
- `com.momosoftworks.coldsweat.mixin.MixinInventory` → `coldsweat`
- `net.spell_engine.mixin.client.MinecraftMixin` → `spell_engine`

## Limitations

1. **Requires restart**: Mixins are loaded very early, config changes need a restart
2. **Best effort**: Some mods may use non-standard package naming
3. **System properties are preferred**: They're read before config files
4. **⚠️ LOCAL ONLY**: The mixin plugin only blocks mixins where LobbyChannelStub is installed
   - **Server installation**: Blocks server-side mixins only
   - **Client installation**: Blocks client-side mixins only
   - **To block client crashes**: Players must install LobbyChannelStub on their client
5. **Cannot retroactively block**: Mixins are applied during class loading, before connection

## Client-Side Installation (For Players)

**⚠️ IMPORTANT: To block client-side mod crashes, players must install LobbyChannelStub on their client.**

### Installation Steps for Players

1. **Download** the same version of LobbyChannelStub that the server uses
2. **Place** the `.jar` file in your `.minecraft/mods/` folder
3. **Configure** the blacklist in one of two ways:

   **Option A: Config File** (Create `config/lobbychannelstub-common.toml`):
   ```toml
   clientModBlacklist = ["betterthirdperson", "musketmod"]
   blockBlacklistedMixins = true
   ```

   **Option B: Launch Argument** (Easier for testing):
   ```
   -Dlobbychannelstub.mixin.blacklist=betterthirdperson,musketmod
   ```

4. **Restart** Minecraft

### Verification (Client Log)

Check `logs/latest.log` for:
```
[LobbyChannelStub] Loading mixin plugin...
[LobbyChannelStub] Mixin blacklist active: [betterthirdperson]
[LobbyChannelStub] ❌ BLOCKED mixin: io.socol.betterthirdperson.mixin.CameraMixin (mod: betterthirdperson)
```

## Troubleshooting

### Client Still Crashing After Server-Side Configuration?

**This is expected behavior.** The server cannot block client-side mixins. Players must:
- Install LobbyChannelStub on their client
- Configure the blacklist locally
- Or remove the problematic mod from their client

### Mixin not being blocked?

1. Check the mod ID in the log:
   ```
   Mixins in Stacktrace:
   io.socol.betterthirdperson.mixin.CameraMixin
   ```
   Extract the mod ID: `betterthirdperson`

2. Add it to the blacklist exactly as shown

3. Restart the game/server

### Too many mods blocked?

The plugin uses heuristics to detect mod IDs. If it's blocking too much, use system properties to specify only the problematic mods:

```bash
-Dlobbychannelstub.mixin.blacklist=onlyproblematicmod
```

## Technical Details

- Plugin class: `com.tharidia.mixin.LobbyMixinPlugin`
- Implements: `IMixinConfigPlugin` (Mixin framework)
- Loading priority: **Very early** (before mod initialization)
- Config precedence: System Property > Environment Variable > Config File

## See Also

- [PLAYER_INSTRUCTIONS.md](PLAYER_INSTRUCTIONS.md) - General player instructions
- [README.md](README.md) - Main mod documentation
