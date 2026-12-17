# Testing Armor Toggle

The test target is Minecraft Java Edition **26.3** on Windows with Java 25, Fabric Loader **0.20.1**, Fabric API **0.169.0+26.3** and OpenGL. The build uses Gradle **9.6.0** and Fabric Loom **1.17.21** with the names shipped in the unobfuscated client. [Minecraft 26.3 release notes](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-3) · [Fabric 26.3 development notes](https://www.fabricmc.net/2026/09/15/263.html)

## Automated checks

| Test | Coverage |
| --- | --- |
| Unit tests | Mode cycle, independent player toggles, all 128 mode/slot/elytra combinations, file round trips and malformed settings recovery |
| Singleplayer | Native key rebinds, settings apply and cancel, all four modes and each slot, armor restoration, front and rear third person, first-person held items, inventory preview, startup reload, world changes, dimension transfer and respawn |
| Render submissions | Local and simulated remote players, leather dye, trims, enchantment glint, skin, capes, elytra, held items, and checks for zombies, skeletons, armor stands and mannequins |
| Gameplay state | Inventory and item component snapshots, damaged enchanted armor, armor and toughness, server knockback resistance and active status effects |
| Dedicated server | Join and reconnect to a loopback vanilla 26.3 server, verify a server-equipped helmet and armor value persist when the helmet is hidden |

## Client mod matrix

The singleplayer rendering and controls suite passed with only Fabric API, with Mod Menu **21.0.3**, and with the following mods installed together alongside Mod Menu.

| Mod | Version tested |
| --- | --- |
| Sodium | 0.9.4 for 26.3 |
| Iris | 1.12.3 for 26.3 |
| Entity Model Features | 3.3.16 |
| Entity Texture Features | 7.2.10 |
| 3D Skin Layers | 1.12.0 |
| Replay Mod | 26.3-2.6.28 |

The packaged release JAR passed with the same mod set, [MakeUp Ultra Fast 9.6b](https://modrinth.com/project/izsIPI7a/version/lmC9ppNR) enabled through Iris, and a test resource pack that replaces the diamond helmet and leggings textures. Both replacement textures drew normally when visible and disappeared when hidden.

Replay Mod started recording and wrote a replay file during the test. Its bundled ViaVersion library logged a protocol initialization error. Replay playback and export, custom entity model packs, live two-account play, online-mode servers, Paper, Fabric dedicated servers and Realms are outside the verified matrix.

## Run the checks

Use the wrapper from the repository root. Replace `./gradlew` with `gradlew.bat` on Windows.

```sh
./gradlew build
./gradlew -PclientTests runClientGameTest
./gradlew -PclientTests -PverifyRestart -PwithModMenu runClientGameTest
```

The client suite opens a game window, creates disposable worlds and writes screenshots under `build/run/clientGameTest/screenshots`. The first run saves a helmet-only setting with elytra hidden. The second launch checks that the saved choice is loaded at startup before running the suite again. For a mod or shader test, place the compatible JARs in `build/run/clientGameTest/mods` and configure the test instance’s shader or resource packs. Leave your normal Minecraft instance separate.

For the dedicated check, use a throwaway Mojang 26.3 server bound to `127.0.0.1` in offline mode so the Fabric test account can join. Give the test user `Player0` operator permissions on that instance so it can equip the test helmet. Run `./gradlew -PclientTests -PvanillaServerPort=26643 runClientGameTest`, substituting your loopback server port.
