# TickTweaks

TickTweaks is a Fabric mod for Minecraft 1.20.1 with client-side shortcuts for
tick rate, a toggle for server-side neighbor block updates, and integrations
for WorldEdit and Tweakeroo.

## Features

- **Tick-rate shortcuts:** Hold **Ctrl** and scroll the mouse wheel while in
  the game to change the tick rate. Scrolling up steps through **0.1, 1, 2, 5,
  10, 20, 40, 80, 160**, then doubles each step up to **500 TPS**; scrolling
  down reverses the sequence. The displayed **20.0** is green, while the rest
  of the tick-rate message is white. TickTweaks sends the resulting
  `tick rate <value>` command, so the current server or single-player
  environment must support that command. The last selected rate is resent when
  joining a world or server.
- **Tick-freeze toggle:** Press **P** to toggle the server's tick freeze using
  `/tick freeze`. The current server or single-player environment must support
  that command.
- **Tick step:** Pressing **0** sends `/tick step` once immediately. Holding it
  for about 300 ms starts repeating the command while in-game. The current
  server or single-player environment must support that command.
- **Neighbor-update toggle:** Press **G** to turn neighbor updates off or on.
  This cancels neighbor-update calls in the server world logic (including
  observer detection ticks), rather than merely changing a client-side display.
  The current state is shown in the action bar. The setting is saved separately
  for each single-player world and defaults to on.
- **WorldEdit join command:** On joining a world or server, TickTweaks attempts
  to run `//perf neighbors off`. This requires a compatible WorldEdit
  installation and permission to run the command.
- **Tweakeroo gamma reset:** If Tweakeroo is installed, TickTweaks toggles its
  gamma-override feature off and back to its previous state on each world join.
  This is intended to refresh the feature without changing whether it is on or
  off.

## Requirements

- Minecraft **1.20.1**
- Fabric Loader **0.15.0 or newer**
- Fabric API
- Java **17** or newer

WorldEdit and Tweakeroo are optional; their corresponding integrations only
run when the relevant mod is available. The tick-rate shortcut requires the
environment to recognize the `tick rate` command.

## Installation

1. Install Fabric Loader for Minecraft 1.20.1.
2. Put the TickTweaks JAR and Fabric API JAR in your Minecraft `mods` folder.
3. Optionally install WorldEdit and/or Tweakeroo to use those integrations.

TickTweaks is loaded as a client mod, but its neighbor-update mixins run in the
integrated server used by single-player worlds, so the toggle changes server
world behavior there. It does not install the mod on a dedicated or remote
multiplayer server; the server must have corresponding support for its
neighbor-update behavior to be affected.

## Build from source

With Java 17 or newer installed, run the Gradle wrapper from the project
directory:

```powershell
.\gradlew.bat build
```

The built mod JAR is placed in `build\libs`.
