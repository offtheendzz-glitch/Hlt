# HLT 1.2.0 source

Paper plugin upgrade based on the supplied HLT 1.1.0 source. Existing `playerdata.yml` fields are preserved: rating, kills, deaths, streak, best-streak, icon and color.

## Features
- 10 configurable rating tiers and the requested HEX palette.
- Two floating TextDisplay nametag lines: LuckPerms prefix + player name, then `🗡 HLT <tier>`.
- PlaceholderAPI: `%hlt_rating%`, `%hlt_kills%`, `%hlt_deaths%`, `%hlt_kd%`, `%hlt_streak%`, `%hlt_beststreak%`, `%hlt_tier%`, `%hlt_tier_color%`, `%hlt_icon%` (also keeps `%hlt_color%`).
- Cosmetic lightning effect on PvP deaths; it does not deal damage or start fire.
- Existing menu, rating changes, anti-farm and YAML storage retained.

## Build
Requires JDK 25 and Gradle 8.14+ (or compatible Gradle supporting Java 25 toolchains). Run `gradle clean build`; output: `build/libs/HLT-1.2.0.jar`.

Install PlaceholderAPI and LuckPerms for their integrations. TAB remains supported for its scoreboard. Do not configure another plugin to create an additional HLT hologram.

## Important nametag note
The two lines are separate floating TextDisplay entities, not scoreboard teams, so HLT does not take over TAB's team entries. The normal Minecraft player nameplate may still be visible depending on server/client/TAB nametag settings; hide the vanilla nameplate in TAB if you see it underneath. The plugin does not create a second TAB team.
