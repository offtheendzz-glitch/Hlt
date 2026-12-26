# ENDMC Realm 1.1.0

A fresh replacement for ENDMC Icon Selector / old HLT rank display. Java 25 target, Paper 1.21.11.

## Realm path
Lowest to highest: LT5 → LT4 → LT3 → LT2 → LT1 → HT5 → HT4 → HT3 → HT2 → HT1. New players start at LT5. HT is gated behind LT1 when configured.

## Features
- Persistent UUID profiles: realm tier, rating points, kills, deaths, current/best streak and chosen icon.
- PvP rating gain/loss, configurable repeat-kill protection window and streak tracking.
- Free multi-page icon selector: `/realm icon`; `/realm` opens profile GUI.
- Separate realm tier colours and RGB gradient output.
- PlaceholderAPI expansion for TAB, LPC/chat formats, scoreboard and TAB-managed nametags.
- Admin commands: `/realm promote <player>`, `/realm demote <player>`, `/realm set <player> <LT5..HT1>`, `/realm points <player> <amount>`, `/realm reset <player>`, `/realm reload`.

## Placeholders
`%endmcrealm_prefix%`, `%endmcrealm_realm%`, `%endmcrealm_raw%`, `%endmcrealm_icon%`, `%endmcrealm_color%`, `%endmcrealm_group%`, `%endmcrealm_points%`, `%endmcrealm_kills%`, `%endmcrealm_deaths%`, `%endmcrealm_streak%`, `%endmcrealm_beststreak%`, `%endmcrealm_progress%`.

Example TAB/LPC text: `%endmcrealm_prefix% &f%player_name%`. Example scoreboard line: `&#D6A6FFRP: &f%endmcrealm_points%`. TAB remains responsible for rendering the actual nametag and scoreboard; this plugin supplies placeholders. LPC remains responsible for chat layout.

## Build
Push the repository to GitHub and run the included Actions workflow. It uses Temurin Java 25 and Gradle 8.14.3. Artifact: `ENDMC-Realm-*.jar`.

## Install / replacement
Back up the old Icon Selector/HLT data first, stop the server, remove the old plugin JAR (and its data folder only if you no longer need it), then install the new JAR and restart. Keep PlaceholderAPI, TAB, LPC and LuckPerms. Do not delete their folders. Test on a staging server first.

Note: Java 25/Paper 1.21.11 build is configured in CI; it must complete successfully in GitHub Actions before installing.
