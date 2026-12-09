# HLT 1.2.2 – ENDMC TAB integration

## Changes in 1.2.2
- HLT no longer creates floating TextDisplay nametags. TAB remains the only system responsible for the player nametag.
- Added PlaceholderAPI placeholders `%hlt_display%` and `%hlt_line%` for one HLT line in TAB.
- The display placeholder uses the player's selected icon and color and shows their current HLT tier.
- Existing placeholders remain available: `%hlt_rating%`, `%hlt_kills%`, `%hlt_deaths%`, `%hlt_kd%`, `%hlt_streak%`, `%hlt_beststreak%`, `%hlt_tier%`, `%hlt_tier_color%`, `%hlt_icon%`, `%hlt_color%`.
- Fixed inventory interaction: normal clicks and drags inside the player's own inventory remain usable while the HLT menu is open; shift-click and double-click collection are blocked to protect menu items, and drags involving menu slots are blocked. The listener only applies while an HLT menu is actually open.
- Kept the icon/color customization menu and HLT data format.

## TAB setup
In your TAB `groups.yml` or the relevant `tablist-name-format` / `tagprefix` layout, add this placeholder as a separate line immediately after your existing money line:

```yaml
- '%vault_eco_balance_formatted%'
- '%hlt_display%'
```

Keep your existing rank, player name, health and money lines unchanged. The exact YAML section depends on your current TAB layout; only add `%hlt_display%` below the money line.

Default HLT line format is configurable in `config.yml`:

```yaml
tab:
  hlt-format: "&f{icon} HLT {color}{tier}"
```

Available tokens: `{icon}`, `{color}`, `{tier}`, `{rating}`, `{kills}`. `%hlt_line%` is an alias of `%hlt_display%`.

## Build
Requires JDK 25 and a compatible Gradle installation. Run `gradle clean build`. Output: `build/libs/HLT-1.2.2.jar`.

Install PlaceholderAPI. TAB will resolve the placeholder through PlaceholderAPI. This source package does not modify your TAB configuration automatically; add the one placeholder line shown above.
