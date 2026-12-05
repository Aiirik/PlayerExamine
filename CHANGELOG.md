# Changelog

## 1.4.0 - 5 Dec 2026

### Features

- Adds an arrow beside the overlay's GE and HA totals to move the current examine to the Player Examine sidebar. The sidebar keeps your selected tab and shows compact item rows with icons, GE and HA prices, hover details, and wiki links.
- Adds **Side panel view** to show or hide the arrow and inspector sidebar button.
- Adds a default view selector under **Overlay** and an option to use RuneLite's neutral colors under **Side Panel**.
- Adds **Clear** and **Examine self** to the sidebar, with native-size RuneScape fonts and borderless equipment icons.
- Adds shared session-only examine history for the overlay and side panel, with separate visibility settings and limits of 3, 5, or 10 entries.
- Adds side panel options for green GE prices, equipment slot labels, and three item icon sizes.

### Fixes

- Makes wiki clicks follow the visible equipment rows in the List and Hybrid layouts.

- Fixes the plugin failing to build after RuneLite changed item prices to `long` for items worth more than 2,147,483,647 gp.

## 1.3.0 - 1 Sep 2026

### Features

- Adds a `RuneLite` theme preset that follows RuneLite's configured overlay color.
- Adds an overlay corner radius setting.

## 1.2.0 - 29 Aug 2026

### Features

- Adds a `Both` value format for overlay footer totals and item hover tooltip values, showing long and compact values together, such as `1,200,000 (1.2m)`.
- Adds an optional Color Sharing side panel for creating named color themes, applying saved themes through a `Panel theme` custom theme entry, importing pasted theme text, and exporting themes to the clipboard.
- Adds a configurable notification text color for update and theme-sharing messages.

### Fixes

- Improves compact value formatting to use RuneScape-style `k`, `m`, and `b` suffixes, such as `90.7k`, `254k`, `1.25m`, and `237m`.
- Hides the duplicate compact value in `Both` mode when a value cannot be shortened, such as `500`.

## 1.1.1 - 28 Aug 2026

### Fixes

- Fixes custom theme color edits not being saved for Custom Color Bases when switching between bases.
- Fixes resetting a custom theme color while using a preset base restoring the `Classic` default instead of that base's default.

## 1.1.0 - 28 Aug 2026

### Features

- Adds a new grey/white `Light` theme preset.
- Renames the original light preset to `Light classic`.
- Adds a `Custom color base` dropdown to use a preset as the starting point for a custom theme.
- Adds persistent `Custom 1`, `Custom 2`, and `Custom 3` color bases for saving custom theme variants.
- Adds configurable text shadow behavior with `Auto`, `On`, and `Off` modes.
- Adds an option to use bold text throughout the overlay.
- Adds options for item and stats tooltip backgrounds and label/value text to match the selected theme or custom overlay colors, with separate tooltip transparency controls.
- Adds custom overlay colors for stats labels, stats levels, active tabs, and inactive tabs.

### Fixes

- Fixes doubled-looking overlay text on light backgrounds by disabling text shadows automatically for light themes.
- Fixes stats tab level colors not following custom overlay colors or theme presets.
- Fixes tab text being tied to the combat text color.


## 1.0.0 - 11 Aug 2026

Initial release of Player Examine, including:

### Features

- Adds a right-click `Examine` option for players.
- Opens a movable RuneLite overlay after examining a player.
- Renders `Visual`, `List`, and `Hybrid` equipment layouts.
- Supports an optional stats tab with visual or list-style display.
- Shows hover tooltips for equipped items.
- Supports GE, HA, and total value display.
- Supports long or compact value formatting for item hover values and overlay footer totals, with compact formatting as the default.
- Supports item bonus comparison against your currently equipped item.
- Supports optional item wiki search on slot click.
- Supports separate hover tooltip controls for item text, labels, values, and bonus deltas.
- Shows stats hover tooltips with skill name, rank, experience, and remaining XP.
- Uses a hiscore-backed stats tab with OSRS skill ordering.
- Uses OSRS skill icons in the visual stats tab, with optional weapon icon overrides for Attack.
- Supports configurable overlay width, transparency, light and themed color presets including Saradomin, opening glow, and text colors.
- Supports choosing Equipment, Stats, or Remember last from a single default tab setting.
- Supports optional GE value threshold glow on equipment slot borders.
- Keeps the overlay open through short loading transitions such as tunnels and area changes.
- Auto-expands list and hybrid overlays when item text would otherwise clip.
- Lets you add the `(Members)` suffix in item names.
- Includes configurable overlay colors, list-style colors, tooltip colors, and stats hover tooltip settings.
- Includes update notices for new plugin versions.
