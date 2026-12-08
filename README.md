# HLT

Starter source project for the Hynel SMP HLT plugin.

## Current starter features
- `/hlt` opens a 54-slot profile menu.
- `/hlt reload` reloads `config.yml`.
- Configurable LuckPerms rank color map.
- Configurable HLT tier names/colors.
- 15 configurable sword symbols and a 10-color palette.
- Optional PlaceholderAPI expansion with `%hlt_rating%`, `%hlt_kills%`, `%hlt_deaths%`, `%hlt_kd%`, `%hlt_tier%`, `%hlt_tier_color%`, `%hlt_icon%`, `%hlt_color%`.
- Soft-dependencies for TAB, LuckPerms and PlaceholderAPI.

## Build
Requires JDK 25 and Gradle:
`gradle build`

Output JAR:
`build/libs/Hynel-HLT-1.0.0.jar`

## Important
This is the initial source foundation. Persistent player statistics, Elo calculations, kill/death listeners, anti-farm cooldown, clickable customization GUI, LuckPerms primary-group lookup, and live TAB nametag formatting still need to be implemented and tested against the exact Paper/TAB versions before production use. The placeholders currently return starter values.
