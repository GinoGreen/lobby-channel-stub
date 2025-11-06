# LobbyChannelStub - Client Installation Guide

## 🎮 For Players: How to Fix Client Crashes

If you're experiencing crashes when connecting to a server that uses LobbyChannelStub (like `NullPointerException` from `betterthirdperson` or similar mods), you can fix them by installing LobbyChannelStub on your client.

---

## 🚀 Quick Installation (Recommended)

### Step 1: Download LobbyChannelStub

Ask your server administrator for the **exact same version** of LobbyChannelStub they're using, or download it from the official source.

### Step 2: Install the Mod

1. Locate your `.minecraft` folder:
   - **Windows**: `%APPDATA%\.minecraft`
   - **macOS**: `~/Library/Application Support/minecraft`
   - **Linux**: `~/.minecraft`

2. Place the `LobbyChannelStub-x.x.x.jar` file in the `mods/` folder

### Step 3: Configure (Choose One)

#### Option A: Quick Launch Argument (Easiest)

Add this to your Minecraft launcher's JVM arguments:

```
-Dlobbychannelstub.mixin.blacklist=betterthirdperson,musketmod,craftedcore
```

**How to add launch arguments:**
- **Prism Launcher**: Edit Instance → Settings → Java → JVM arguments
- **ATLauncher**: Edit Instance → Java/Minecraft → Additional Java Parameters
- **CurseForge**: Settings → Game Specific → Additional Arguments
- **Vanilla Launcher**: Installations → Edit → More Options → JVM Arguments

#### Option B: Config File (Persistent)

1. Start Minecraft once to generate the config
2. Edit `config/lobbychannelstub-common.toml`:

```toml
# Add the mods that are causing crashes
clientModBlacklist = [
    "betterthirdperson",
    "musketmod", 
    "craftedcore",
    "spell_engine",
    "fallingtrees"
]

# Enable mixin blocking
blockBlacklistedMixins = true
```

3. Restart Minecraft

---

## 🔍 Verification

After installation, check your game log (`logs/latest.log`) for:

```
[LobbyChannelStub] Loading mixin plugin...
[LobbyChannelStub] Mixin blacklist active: [betterthirdperson, musketmod]
[LobbyChannelStub] ❌ BLOCKED mixin: io.socol.betterthirdperson.mixin.CameraMixin
```

If you see these messages, the mod is working correctly!

---

## 🛠️ Common Issues & Solutions

### Issue 1: Still Crashing with Same Mod

**Solution:** Check the crash log for the exact mixin package:

```
at io.socol.betterthirdperson.mixin.CameraMixin
```

Extract the mod ID (part before `.mixin.`): `betterthirdperson`

Add it to your blacklist.

### Issue 2: Don't Know Which Mod to Block

**Solution:** Look at the crash log's "Mixins in Stacktrace" section and find lines like:

```
io.socol.betterthirdperson.mixin.CameraMixin (betterthirdperson.mixins.json)
```

The mod ID is: `betterthirdperson`

### Issue 3: Too Many Mods to Block

**Solution:** Start with the most common problematic mods:

```toml
clientModBlacklist = [
    "betterthirdperson",  # Camera crashes
    "musketmod",          # MultiPlayerGameMode crashes  
    "craftedcore",        # Game mode tick crashes
    "spell_engine",       # Player interaction issues
    "fallingtrees"        # Block breaking crashes
]
```

Then add more based on your specific crashes.

---

## 📋 Server Administrator Instructions

If you're a server admin, share this with your players:

### Quick Copy-Paste Instructions for Players

```
1. Download: [LobbyChannelStub from server files]
2. Place in: .minecraft/mods/
3. Add launch argument: -Dlobbychannelstub.mixin.blacklist=betterthirdperson,musketmod
4. Restart Minecraft
```

### Alternative: Pre-configured Client Modpack

Create a modpack with:
- LobbyChannelStub included
- Pre-configured `config/lobbychannelstub-common.toml`
- Distribute to players via CurseForge/Modrinth

---

## ❓ FAQ

### Q: Why can't the server block my client mods?

**A:** Mixin plugins run locally. The server can only block server-side mixins, not client-side ones. You need LobbyChannelStub on your client to block client-side mixins.

### Q: Will this affect my gameplay?

**A:** Only the blocked mods' features will be disabled. Visual/cosmetic mods like `betterthirdperson` will stop working, but you won't crash.

### Q: Do I need to remove the problematic mods?

**A:** No! LobbyChannelStub blocks their mixins while keeping the mods installed. However, if you don't use those mods, removing them is cleaner.

### Q: Can I use this on single-player?

**A:** Yes, but it's designed for multiplayer. In single-player, just remove problematic mods instead.

### Q: Is this compatible with Fabric/Forge/NeoForge?

**A:** LobbyChannelStub is currently designed for NeoForge. Check with your server admin for the correct version.

---

## 🆘 Still Having Issues?

1. **Enable debug logging:**
   ```
   -Dlobbychannelstub.debug=true
   ```

2. **Check the full game log** (`logs/latest.log`)

3. **Share the crash report** with your server administrator

4. **Try removing mods one by one** to isolate the problematic one

---

## 📚 Additional Resources

- [Full Documentation](README.md)
- [Mixin Blocking Technical Details](MIXIN_BLOCKING.md)
- [Server Configuration Guide](SERVER_SETUP.md) (for admins)
