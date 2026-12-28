# ENDMC Kill Cosmetics

- Paper API target: 26.3
- Java: 25
- 100 configurable kill cosmetics.
- `/cos` and `/cosmetics`; `/cos toggle`; `/cos reload`.
- All ranks can purchase. No rank permissions are used for ownership or shop access.
- Purchases use the existing `ENDMC-Token-Premium` plugin API (`getTokenBalance` / `setTokenBalance`).
- Snowburst is free and uses snowball item particles only; it does not spawn projectile entities, damage players, drop items, or modify blocks.
- Effects are scheduled only while active, with global concurrent-effect and per-tick particle caps.
- Player ownership and equipped effect are saved in `plugins/ENDMC-KillCosmetics/players.yml`.

## Install
1. Build with GitHub Actions (Java 25) or `gradle clean build`.
2. Install the existing `ENDMC-Token-Premium` plugin.
3. Put `ENDMC-KillCosmetics-1.0.0.jar` into `plugins/`.
4. Restart Paper 26.3.
5. Configure names, prices, particles, sounds and animation types in `plugins/ENDMC-KillCosmetics/config.yml`.

The Token plugin must be enabled and expose the public API found in the supplied HynelToken source. If it is missing, purchases fail safely and do not mark an effect as owned.

## Shop
- Left-click an unowned effect to buy it.
- Left-click an owned effect to equip it.
- Right-click an effect to preview it.
- Snowburst is free; other prices are configurable in `config.yml`.
- All 100 effects are visible through pages.
