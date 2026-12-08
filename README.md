# Keybind Profile Manager
A client-side Fabric mod for Minecraft Java 1.21.1 (Java 21).
## Features
- Multiple ordered control profiles; the protected `Default` profile cannot be deleted.
- Per-profile activation keys. Profiles sharing a key are cycled in their displayed order.
- Two synchronized editor views: **Functions → Keys** and **Keys → Functions**.
- Multiple keys per function and multiple functions per key.
- Add a key with the **+** action and the **PRESS KEY / Restart / Gotowe** capture dialog.
- Remove one exact relationship by clicking its `[value ×]` token.
- Persistent configuration in `.minecraft/config/keybind-profile-manager.json`.
- Open the profile manager using **F8**.
## Dependencies
- Fabric Loader (required), Minecraft 1.21.1 and Java 21.
- **Fabric API is not required.** Tick handling uses a client Mixin and input polling uses GLFW.
## Build
Use Java 21 and run `gradle build`. GitHub Actions builds the mod and uploads the JAR artifact.
## Important implementation note
The mod remaps registered Minecraft keybinding actions on the client. Multiplayer servers may restrict custom controls or altered input behavior; server rules always take precedence.
