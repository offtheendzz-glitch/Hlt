# ENDMC Icon Selector

## Build on GitHub
1. Upload this project to a GitHub repository.
2. Open **Actions** and run **Build ENDMC Icon Selector**, or push to `main`.
3. Download the `ENDMC-IconSelector` artifact from the completed workflow.

## Install
Put the JAR in the server's `plugins` folder and restart. PlaceholderAPI is optional.

## Commands
- `/icon` or `/icons` - open the item selector GUI
- `/icon none` - clear your selection
- `/icon set <player> <icon|none>` - admin set
- `/icon reload` - reload command

## Permissions
- `endmcicon.use` (default true)
- `endmcicon.admin` (default op)

## PlaceholderAPI
- `%endmcicon_icon%` - selected plain-text identifier, e.g. `MACE`
- `%endmcicon_name%` - same identifier
- `%endmcicon_key%` - lowercase identifier, e.g. `mace`

## Important rendering limitation
The GUI uses the actual vanilla Minecraft item stacks (including the vanilla MACE texture).
A normal Paper plugin cannot embed an item's 3D/2D texture inline beside a player's name in
TAB, ordinary LPC chat, or the nametag above a player. Those text surfaces render text
components, not inventory item icons. Without a client resource pack/custom font, the
placeholders can only return text identifiers such as `MACE`, not the item's picture.
This project does not install or send a resource pack.
