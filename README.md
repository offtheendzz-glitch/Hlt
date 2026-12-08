# HLT 1.1.0

HLT PvP statistics and profile plugin for Paper.

## Included
- `/hlt` 54-slot profile GUI, PvP stats and rating leaderboard.
- Kill/death tracking, killstreak and best streak.
- Configurable rating gain/loss and same-victim anti-farm cooldown.
- Player-selectable icon and color stored in `playerdata.yml`.
- PlaceholderAPI: `%hlt_rating%`, `%hlt_kills%`, `%hlt_deaths%`, `%hlt_kd%`, `%hlt_streak%`, `%hlt_beststreak%`, `%hlt_tier%`, `%hlt_tier_color%`, `%hlt_icon%`, `%hlt_color%`.
- `/hlt reload`.

## Build
Requires JDK 25 and Gradle 9.1+.
Run `gradle build`; output is in `build/libs/`.

## Notes
- This source does not automatically rewrite TAB or LuckPerms nametags. Use TAB formatting with the HLT placeholders and your existing LuckPerms prefix, so HLT does not overwrite rank prefixes.
- Rating is a simple configurable fixed gain/loss system, not a competitive Elo formula.
- Compile against the Paper API version used by your server. The `26.3.build.+` dependency must exist in the configured Paper repository.
