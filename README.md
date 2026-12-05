# Player Examine

RS3-inspired player examine overlay for RuneLite.

Player Examine turns player examines into a compact, configurable overlay for checking equipment, values, bonuses, and hiscore stats without leaving the game view. It supports multiple display styles, detailed hover tooltips, and a stats tab that mirrors the OSRS skills layout.

<table>
  <tr>
    <td valign="top">
      <img src="images/examine1.png" alt="Example overlay 1" />
    </td>
    <td valign="top">
      <img src="images/examine2.png" alt="Example overlay 2" />
    </td>
  </tr>
</table>

## Features

- Adds a right-click `Examine` option for other players
- Opens a movable overlay after examining a player
- Moves the current examine into the Player Examine side panel with the bottom-right arrow. Hover an item for its full name, slot, and prices in your selected format. The top-right arrow closes the panel and restores the overlay. Turn off **Side panel view** under **Overlay** to hide the inspector and both arrows.
- Set the default view to **Overlay**, **Side panel**, or **Remember last** under **Overlay**. Under **Side Panel**, enable **Remove theme colors** to use the standard RuneLite background and neutral text.
- Under **Side Panel**, **Green price text** and **Show equipment slots** are enabled by default. Choose **Default**, **Big**, or **Bigger** for item icons.
- Use **Examine self** to view your own equipment and stats in the sidebar, or **Clear** to empty the inspector and keep it open.
- Reopen recent examines from the side panel's **History** button or the overlay's bottom-left list button. **Overlay history button** under **Overlay** and **Examine history** under **Side Panel** each offer **Disabled**, **3**, **5**, or **10**. Both views share the same session history. The larger enabled limit determines how many examines are kept until logout or world hop.
- Supports `Visual`, `List`, and `Hybrid` equipment layouts
- Supports an optional stats tab with visual or list-style display
- Shows item hover tooltips with GE value, HA value, equipment bonuses, compare deltas, and optional wiki links
- Shows stats hover tooltips with skill name, rank, experience, and remaining XP
- Supports total value display in the overlay footer, with long, compact, or combined value formatting
- Supports hiding slots marked `Not visible from examine`
- Includes configurable overlay width, transparency, editable light and themed color preset bases including Saradomin, and text colors
- Includes a `RuneLite` theme preset that follows RuneLite's configured overlay color
- Includes separate color groups for overlay, list-style rows, item hover tooltips, and stats hover tooltips
- Includes an optional Color Sharing side panel for saved named themes, with a `Panel theme` custom theme entry, active-theme indicator, and clipboard export
- Includes optional opening glow, default tab choices including `Remember last`, and custom Attack icon choices for the visual stats tab
- Supports configurable Player Examine notification text color
- Supports optional GE value threshold glow on equipment slot borders
- Keeps the overlay open through short loading transitions such as tunnels and area changes
- Includes login update notifications

## Configuration

<table>
  <tr>
    <td valign="top">
      <img src="images/playerexamineconfigs1.png" alt="Configuration options 1" />
    </td>
    <td valign="top">
      <img src="images/playerexamineconfigs2.png" alt="Configuration options 2" />
    </td>
  </tr>
</table>

## Change log

 Click to view the <a href="https://github.com/Aiirik/PlayerExamine/blob/master/CHANGELOG.md">CHANGELOG</a>
