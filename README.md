# UltraSmooth Diagnostics — Minecraft 1.16.5

A small client-side diagnostic mod for measuring frame pacing while moving and turning the camera.

## What this first version does
- Displays the game's reported FPS.
- Samples recent frame intervals and shows the average and worst recent frame time.
- Press **F8** to hide or show the overlay.

## Important limitation
This is a diagnostic first build, not a performance optimizer. It does not claim to remove lag. The measurements help identify whether the stutter is caused by irregular frame delivery, and provide useful evidence before we add targeted optimizations.

## Build on GitHub
1. Create a new **public or private** repository named `UltraSmooth-1.16.5`.
2. Upload the contents of this ZIP to the repository root (including the hidden `.github` folder).
3. Open **Actions** and allow workflows if GitHub asks.
4. Run **Build UltraSmooth**, or push a commit to trigger it.
5. Open the successful workflow run, then download the `UltraSmooth-1.16.5` artifact.
6. Put the JAR from the downloaded artifact in the `mods` folder with Fabric Loader and Fabric API for Minecraft 1.16.5.

## Test procedure
In the same world and with the same video settings:
1. Stand still for 20 seconds.
2. Walk in a straight line while turning the camera for 20 seconds.
3. Note the average frame time and worst recent frame time when the stutter happens.
4. Repeat once with the overlay hidden (F8) to check whether the overlay itself affects performance.

Do not compare results from different worlds or different settings.
