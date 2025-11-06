# LobbyChannelStub

**A Minecraft 1.21.1 NeoForge server-side mod that allows players with different mod lists to connect to your lobby/queue server.**

## 🎯 Purpose

This mod solves the problem of requiring clients to have the exact same mod list as your lobby server. It's designed for scenarios where:

- Your main server is full and players need to wait in a queue
- You want a lightweight lobby server for parkour or waiting areas
- You don't want to install all heavy mods from the main server just for a lobby

## ✨ Features

- **Channel Verification Bypass**: Intercepts and handles mod channel verification during login
- **Configurable Whitelist**: Choose which mod IDs to accept from clients
- **Wildcard Support**: Use `*` to accept any client mod configuration
- **Server-Side Only**: Only needs to be installed on the server
- **Debug Logging**: Optional detailed logging for troubleshooting

## 🚀 Installation

1. Download the mod JAR file
2. Place it in your server's `mods` folder
3. Start the server once to generate the config file
4. Edit `config/lobbychannelstub-common.toml` as needed
5. Restart the server

## ⚙️ Configuration

The config file is located at `config/lobbychannelstub-common.toml`:

```toml
# Enable channel stubbing to allow clients with different mod lists to connect
enableChannelStub = true

# List of mod IDs that clients can have installed even if the server doesn't have them
# Use '*' to allow all mod IDs (Warning: this makes the server accept any client)
# Examples: 'jei', 'jade', 'optifine', etc.
allowedModIds = ["*"]

# Log channel verification attempts for debugging purposes
logChannelVerification = false
```

### Configuration Options

- **enableChannelStub**: Set to `true` to enable the mod's functionality
- **allowedModIds**: 
  - Use `["*"]` to accept ALL client mods (recommended for lobby servers)
  - Or specify individual mod IDs: `["jei", "jade", "optifine"]`
- **logChannelVerification**: Enable debug logging to see channel verification in action

## 📋 Use Cases

### Lobby Server Setup

**Scenario**: Main server has 50+ mods, but lobby only needs basic functionality

**Solution**: 
1. Install minimal mods on lobby server (just NeoForge + LobbyChannelStub)
2. Set `allowedModIds = ["*"]` in config
3. Players can connect with their full mod list and wait in the lobby
4. When main server has space, transfer them over

### Mixed Mod Environment

**Scenario**: Allow clients with quality-of-life mods to connect

**Solution**:
1. Set `allowedModIds = ["jei", "jade", "inventorysorter", "appleskin"]`
2. Server validates these specific mods are acceptable
3. Clients can use these QoL mods while connecting

## 🔧 Technical Details

### How It Works

The mod uses Mixin injections to intercept two critical points in the connection handshake:

1. **ServerConfigurationPacketListenerImpl**: Handles custom payload packets during configuration
2. **ModdedNetworkQuery**: Validates channel compatibility between client and server

When a client connects with extra mods:
- Normal behavior: Server disconnects client due to channel mismatch
- With LobbyChannelStub: Mixin returns empty mismatch list, allowing connection

### Mixins Used

- `ServerConfigurationPacketListenerImplMixin`: Intercepts custom payload handling
- `ModdedNetworkQueryMixin`: Bypasses channel validation

## ⚠️ Important Notes

1. **Server-Side Only**: This mod only needs to be installed on the server
2. **Security**: Using wildcard `*` allows ANY client to connect - use with caution
3. **Compatibility**: Designed for lobby/queue servers, not for gameplay with mod mismatches
4. **Version**: Currently supports Minecraft 1.21.1 with NeoForge

## 🐛 Troubleshooting

### Players Still Can't Connect

1. Check that `enableChannelStub = true` in config
2. Enable debug logging: `logChannelVerification = true`
3. Check server logs for channel verification messages
4. Ensure the mod is in the server's `mods` folder

### Debug Logging

Enable in config:
```toml
logChannelVerification = true
```

This will log:
- All channel verification attempts
- Which channels are being allowed/blocked
- Client and server channel lists

## 🛠️ Building from Source

```bash
# Clone the repository
git clone <repository-url>
cd LobbyChannelStub

# Build with Gradle (Windows)
gradlew.bat build

# Build with Gradle (Linux/Mac)
./gradlew build

# Output JAR will be in build/libs/
```

## 📜 License

All Rights Reserved (see TEMPLATE_LICENSE.txt)

## 🤝 Contributing

This mod is designed for a specific use case. If you have suggestions or improvements, feel free to fork and modify.

## 💡 Credits

Created for managing lobby/queue servers in modded Minecraft environments.

---

## Additional Resources

- Community Documentation: https://docs.neoforged.net/
- NeoForged Discord: https://discord.neoforged.net/
