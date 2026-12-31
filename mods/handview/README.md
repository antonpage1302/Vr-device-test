# HandView

Standalone client-side Fabric mod for Minecraft 26.3.

- Renders the real Minecraft item models from the main-hand and offhand slots.
- Hides the player arm model.
- Moves held items lower and slightly forward, with left/right separation.
- Uses the regular first-person world render path rather than a HUD overlay, allowing stereo renderers such as StereoCraft to process each eye.
- Does not require Vivecraft, Spatial GUI, or StereoCraft. StereoCraft is an optional co-installed stereo renderer.

Build with Java 25 and Gradle 9.6:

`gradle build`

The distributable JAR is produced in `build/libs/`.

