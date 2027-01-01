# OffTheEnd

Player NPC training plugin for Paper, using Citizens.

## Requirements
- Java 25
- Paper server (default compile target: 1.21.11)
- Citizens installed and enabled before OffTheEnd

## Build
Upload the project to GitHub. The Actions workflow builds the JAR automatically.
You can also run `gradle build` locally.

If your server uses another Paper API version, override the Gradle property:
`gradle build -PpaperVersion=YOUR_PAPER_API_VERSION`

## Commands
- `/offtheend create <name> <skin-player>` — create a player NPC
- `/offtheend list` — list your NPCs
- `/offtheend remove <id>` — remove your NPC
- `/offtheend rename <id> <new-name>` — rename it
- `/offtheend skin <id> <player>` — change skin
- `/offtheend stand <id>` — stop navigation
- `/offtheend follow <id>` — follow the command sender
- `/offtheend totem <id> <on|off>` — equip/re-equip a Totem after resurrection
- `/offtheend hp <id> <1-2048>` — set max health

Each player can create 2 NPCs by default. Configure `max-npcs-per-player` in `config.yml`.
The NPC is a Citizens player NPC, not a real authenticated player account.
