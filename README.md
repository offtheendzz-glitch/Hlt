# HLT 1.2.5 – ENDMC TAB companion line

## What changed
- HLT creates exactly one floating TextDisplay containing only the HLT line. It does not create a rank line or player-name line; TAB remains responsible for those.
- The HLT line uses the player's selected icon and the automatic color of their current HLT tier. Rank colors cannot be overridden by the profile color setting.
- Five ranks are used: HLT 5 (gray), HLT 4 (steel blue), HLT 3 (purple), HLT 2 (gold), HLT 1 (red). Higher rating advances toward HLT 1.
- PlaceholderAPI placeholders remain available: `%hlt_display%` and `%hlt_line%` (same rendered line), plus `%hlt_rating%`, `%hlt_kills%`, `%hlt_deaths%`, `%hlt_kd%`, `%hlt_streak%`, `%hlt_beststreak%`, `%hlt_tier%`, `%hlt_tier_color%`, `%hlt_icon%`, and `%hlt_color%`.
- Keeps the 1.2.2 inventory interaction fix and existing player data format.
- On startup/shutdown, removes old HLT-marked TextDisplays so the previous two-line HLT nametag does not remain.

## Display settings
In HLT `config.yml`:

```yaml
nametag:
  enabled: true
  height: 1.85
  update-ticks: 5
  see-through: true
  shadow: true
```

Adjust `height` if the HLT line appears too high or low relative to TAB's nametag and below-name objective. The default is a starting point; exact spacing depends on the server's TAB layout and client rendering.

## PlaceholderAPI / TAB
Install PlaceholderAPI. The plugin registers `%hlt_display%` and `%hlt_line%` when PlaceholderAPI is present. They can be used in TAB wherever TAB supports PlaceholderAPI placeholders. The HLT-only TextDisplay is enabled by default and already renders the separate HLT line; do not add the placeholder to TAB as well unless you intentionally want a duplicate HLT line. The display format is shared through `tab.hlt-format`.

## Build
Requires JDK 25 and Gradle. Run `gradle clean build`. Output: `build/libs/HLT-1.2.5.jar`.


Version 1.2.5: applies the tier HEX color to the entire overhead HLT nametag (icon, label, and tier), and adds configurable dramatic kill sounds.
