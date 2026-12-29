# ENDMC Kill Cosmetics 1.0.0

Paper 26.3 / Java 25. No resource pack required. All cosmetics use vanilla particles, sounds and GUI items.

## Features
- `/cos` and `/cosmetics` open the shop.
- 100 configurable vanilla-only finishers in `effects.yml`.
- GUI details, preview, purchase, equip and unequip.
- Token bridge uses reflection against the ENDMC Token API methods `getTokenBalance(OfflinePlayer)` and `setTokenBalance(OfflinePlayer, double)`.
- Player ownership, equipped effect and toggle are saved in `plugins/ENDMC-KillCosmetics/players.yml`.
- `/cos toggle`, `/cos unequip`, `/cos reload` (admin permission).
- Snowball Scatter is visual-only snowball item particles; no TNT, damage or block changes.
- Per-effect particle budget and concurrent effect cap.

## Build
Requires JDK 25 and Gradle 8.14+ (Gradle can be installed locally or use the included GitHub Actions workflow). Run `gradle build`; output is `build/libs/ENDMC-KillCosmetics-1.0.0.jar`.

## Install
1. Ensure ENDMC-Token-Premium is installed and enabled.
2. Put the built JAR in `plugins/`.
3. Restart Paper 26.3.
4. Run `/cos` in game.

## Token compatibility
The bridge expects a plugin named `ENDMC-Token-Premium` (fallback `HynelToken`) exposing public methods `getTokenBalance(OfflinePlayer)` and `setTokenBalance(OfflinePlayer, double)`. If your deployed Token JAR uses different method signatures or plugin.yml name, adjust `settings.token-plugin-name` and `settings.token-methods` in `config.yml` or adapt `TokenBridge.java`.
