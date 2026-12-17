# Armor Toggle

Show off your skin while staying fully equipped. Armor Toggle is a client-side Fabric mod for Minecraft Java Edition **26.3**. It controls the appearance of armor on you and other players, including the player model in your inventory. Equipment, item data, protection and server state stay intact.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) **0.20.1 or later** for Minecraft **26.3**. Use **Java 25**.
2. Put the [Armor Toggle release JAR](https://github.com/Armen-Polymath/armor-toggle/releases/latest) and [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=26.3) **0.169.0+26.3 or later for 26.3** in your client instance’s `mods` folder.
3. Launch the Fabric profile. In a world, press **Y** to open Armor Toggle settings. With [Mod Menu](https://modrinth.com/mod/modmenu/versions?g=26.3), you can also open **Mods → Armor Toggle → Configure**.

Only install Armor Toggle on the client where you want the visual effect.

## Controls

Rebind these under **Options → Controls → Key Binds → Armor Toggle**. Changing the mode shows a short action bar message.

| Default | Action |
| --- | --- |
| `[` | Toggle Own Armor |
| `]` | Toggle Other Players’ Armor |
| `U` | Cycle Armor Visibility |
| `Y` | Open Armor Settings |

## Settings

Each hide mode applies the same set of selected slots to its target players. For example, set **Helmets** to **Hide**, set the other slots to **Keep**, then select **Hide all player armor** to hide just helmets on everyone. **Show all armor** displays all armor pieces and remembers your slot selections. Elytra have a separate, optional setting for all players and are visible by default. Click **Done** to apply your changes.

| Mode | Who has the selected pieces hidden |
| --- | --- |
| Show all armor | Nobody |
| Hide my armor only | You |
| Hide other players’ armor only | Other players |
| Hide all player armor | You and other players |

The client saves these preferences in `config/armor_toggle.json` inside the game instance. Close Minecraft before editing the file by hand. This example hides helmets on other players while leaving wings visible.

```json
{
  "mode": "HIDE_OTHERS",
  "slots": ["HELMET"],
  "hideElytra": false
}
```

Valid mode values are `SHOW_ALL`, `HIDE_SELF`, `HIDE_OTHERS` and `HIDE_ALL`. Valid slot values are `HELMET`, `CHESTPLATE`, `LEGGINGS` and `BOOTS`. An empty `slots` list leaves all pieces visible. If an invalid file can be backed up, the mod keeps a copy as `armor_toggle-invalid-*.json` and restores the defaults.

## Rendering and compatibility

The filter applies to the per-piece armor pass, including trims, glint, dye and equipment textures. The player’s skin and outer skin layers still draw, as do held items, shields and capes. Vanilla’s first-person arms and items use their own rendering path. Head items drawn as cosmetics and armor worn by non-player entities such as armor stands, mobs and mannequins retain their vanilla rendering.

Armor Toggle uses Minecraft 26.3’s unobfuscated names and targets the player render-state extraction, the humanoid armor piece submission and the optional elytra pass. It registers no network payloads. Singleplayer, a loopback vanilla dedicated server, and a set of common client mods were exercised. See the [test matrix](TESTING.md) for exact versions and coverage.

## Build from source

Use JDK 25 and the checked-in Gradle 9.6.0 wrapper. On Windows run `gradlew.bat build`. On macOS or Linux run `./gradlew build`. The distributable JAR is `build/libs/armor-toggle-1.0.0+26.3.jar`. See [testing](TESTING.md) for the automated client suite.

[Changelog](CHANGELOG.md) · [MIT License](LICENSE) · [Report an issue](https://github.com/Armen-Polymath/armor-toggle/issues)
