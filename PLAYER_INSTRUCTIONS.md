# LobbyChannelStub - Player & Admin Instructions

## For Players: Connecting to the Lobby Server

This lobby server uses **LobbyChannelStub** to allow connections with certain client-side mods that the server doesn't have.

### Server Configuration

The server admin has configured a **blacklist** of client-side mods that are allowed to connect. If your mod is not on this list, you may need to remove it temporarily.

### Known Incompatible Client-Side Mods

Some client-side mods may cause crashes when connecting to the lobby:

#### Confirmed Problematic:
- **diagonal blocks** (`diagonalblocks-neoforge-21.1.2.jar`)  
  **Error:** `IllegalStateException: Target block tags for ... not empty`  
  **Note:** This mod causes client-side crashes that cannot be fixed server-side
  **Solution:** Remove this mod before connecting to the lobby

- **puzzleslib** (dependency of diagonalblocks)  
  May also need to be removed if diagonalblocks is removed

### How to Remove Mods Temporarily

1. Go to your `.minecraft/mods` folder
2. Create a subfolder called `disabled`
3. Move `diagonalblocks-neoforge-*.jar` into the `disabled` folder
4. Restart Minecraft
5. Connect to the lobby

### After Leaving the Lobby

Once you transfer from the lobby to the main server, you can move the mods back to the `mods` folder and restart.

### Why Does This Happen?

The lobby server is a lightweight server with minimal mods. Some client-side mods (like diagonalblocks) try to process block tags during login, but those blocks don't exist on the lobby server, causing a crash.

The main server has all the mods, so this issue only affects the lobby connection.

### Still Having Issues?

If you continue to have connection problems:
1. Check the error message in your client logs
2. Report the error to server staff with:
   - The mod that's causing the error (from the stacktrace)
   - Your full mod list
3. Try connecting with a minimal modpack first to isolate the problem

---

## For Server Admins: Configuration

### Config File Location
`config/lobbychannelstub-common.toml`

### Configuration Options

```toml
# Enable or disable the channel stubbing feature
enableChannelStub = true

# Blacklist of client-side mod IDs to bypass compatibility checks for
# Only these mods will have their checks bypassed
# Example: ["diagonalblocks", "watervision", "clienttweaks"]
clientModBlacklist = []

# Log channel verification attempts for debugging purposes
logChannelVerification = false
```

### Setting Up the Blacklist

1. **Identify client-only mods** that players use (e.g., minimap, shaders, UI mods)
2. **Add their mod IDs** to `clientModBlacklist`:
   ```toml
   clientModBlacklist = ["diagonalblocks", "watervision", "clienttweaks", "jei"]
   ```
3. **Restart the server**
4. Check logs for: `Bypassing compatibility checks for X client mod(s): [...]`

### Finding Mod IDs

- Check the mod's JAR filename (usually `modid-version.jar`)
- Look in the mod's `neoforge.mods.toml` file
- Check server logs during connection attempts

### Important Notes

- ⚠️ **This mod bypasses NeoForge compatibility checks** - use only on lobby servers
- ⚠️ **Do NOT use on main gameplay servers** where mod synchronization is critical
- ✅ **Safe for lobby/queue servers** with minimal gameplay
- ✅ **Allows players to keep client-side mods** without server-side installation

### Troubleshooting

**Players still can't connect:**
- Check if the mod ID is correctly spelled in the blacklist
- Enable `logChannelVerification = true` to see detailed logs
- Some mods (like diagonalblocks) cause client-side crashes that cannot be fixed server-side

**Too permissive:**
- Remove mod IDs from the blacklist that you want to enforce
- Empty blacklist = no mods bypassed (most restrictive)
