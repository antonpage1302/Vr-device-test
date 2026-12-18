# XR Compatibility Center — ARSHony OS

> Status: architecture proposal and compatibility documentation. The integrations below are not implemented merely by adding this document. Each adapter must be built and tested against the target device and its official SDK/API.

## 1. Goal

XR Compatibility Center is a **flat-mode launcher and diagnostics panel**. It lets the user choose a target ecosystem before starting a session. The launcher itself must stay on the normal 2D phone display: no stereoscopic rendering, headset view, or forced VR mode while configuring.

After the user selects a profile, ARSHony checks prerequisites, shows the planned connection route, and only then offers **Start**. If a required runtime or device is missing, show an unavailable state rather than pretending that interception is working.

## 2. Flat launch screen

Suggested screen:

- Target profile: Steam Frame / SteamVR via DroidDeck / visionOS concept / Meta Quest / Ray-Ban camera.
- Session mode: **Flat (default)** / Cardboard preview / External XR device.
- Runtime/provider: DroidDeck, official Meta SDK, browser camera, or unavailable.
- Capture permissions: camera, microphone, motion sensors, local-network access (only when required).
- Video quality: Auto / Low / Medium / High.
- Tracking: Off / 3DoF / Experimental 6DoF.
- Diagnostics: camera status, frame rate, latency, tracking confidence, connection status.
- Buttons: **Check compatibility**, **Start in flat mode**, **Connect device**, **Stop session**.

The app must never silently switch into VR. The selected mode and destination must be visible before launch.

## 3. Data flow and safe interception model

ARSHony OS is the main shell and session manager. The Quest profile is intended to launch through Virtual Master; the Vision profile is intended to launch through iDroid; DroidDeck is reserved only for the Steam Frame connection path. These emulator apps are separate guest environments, not native ARSHony modules. ARSHony may manage launch and show a guest screen only through interfaces actually exposed by the emulator. ARSHony should not hook arbitrary apps, read private process memory, inject code, or copy files into another runtime. Use documented APIs, user-granted permissions, and explicit adapters.

Proposed flow:

```text
Flat Launcher
    |
    v
Compatibility / Permission Check
    |
    v
ARSHony Session Manager
    |-- Camera Capture Adapter
    |-- Tracking Adapter (IMU / MediaPipe / future VIO)
    |-- Stereo or Flat Renderer
    |-- Diagnostics + Consent State
    |
    v
Provider Adapter (only documented API)
    |-- Steam Frame adapter -> DroidDeck (only this route)
    |-- Vision profile -> iDroid guest (iOS only; visionOS support unverified/not provided)
    |-- Quest profile -> Virtual Master guest (Android VM; Quest/Horizon OS support unverified/not provided)
    |-- ARSHony Ray-Ban camera UI (official camera SDK only, when supported)
```

"Intercept" in this project means receiving frames or tracking data through a permitted camera/API/stream interface. It does **not** mean intercepting encrypted traffic, bypassing platform protections, capturing another app's private surface, or taking control of a headset OS.

## 4. Steam Frame + DroidDeck (the only DroidDeck route)

DroidDeck is used only as the connection/transport layer for a real Steam Frame, if the installed DroidDeck version exposes a supported way to connect to that headset. It is not the runtime for the other ARSHony profiles.

- ARSHony owns the flat launcher, profile selection, session state, and its own UI.
- When Steam Frame is selected, ARSHony hands off or receives only the data that the documented DroidDeck/Steam Frame interface supports.
- Treat the headset's own tracking, compositor, and display pipeline as authoritative.
- Do not assume DroidDeck can emulate Steam Frame or that a generic Cardboard driver is a Steam Frame interface.
- If no documented interface is available, show the profile as Planned/Unavailable rather than claiming it is connected.

Reference: [Valve Steam Frame](https://store.steampowered.com/hardware/steamframe).

## 5. Vision profile via iDroid

The requested route is **ARSHony launcher -> iDroid -> guest display -> ARSHony session panel**, subject to iDroid's documented capabilities and an available screen-sharing/embedding interface.

Important compatibility boundary: the currently identified [tiann/iDroid project](https://github.com/tiann/iDroid) runs an iOS guest on compatible ARM64 Android devices. Its documentation does not establish visionOS or Apple Vision Pro emulation. Therefore:
- ARSHony may provide a Vision Pro-inspired flat launcher/profile and start iDroid as an external guest only if Android permits the launch and iDroid exposes a supported integration path.
- The guest should be labelled **iDroid / iOS**, not visionOS, unless a future verified version explicitly supports visionOS.
- Do not claim visionOS spatial APIs, headset compositor, eye tracking, or hand tracking from iDroid.
- If guest-screen embedding is unavailable, open iDroid as a separate app and show connection state in ARSHony rather than pretending to capture its private surface.

The iDroid project lists substantial device requirements (ARM64, memory/storage requirements) and known GPU compatibility issues. Run its own compatibility check before offering Start. Reference: [iDroid releases and requirements](https://github.com/tiann/iDroid/releases).

## 6. Quest profile via Virtual Master

The requested route is **ARSHony launcher -> Virtual Master -> Android guest -> guest app/screen**, subject to the launch and display interfaces Virtual Master actually exposes.

Important compatibility boundary: [Virtual Master](https://play.google.com/store/apps/details?id=com.clone.android.dual.space) describes itself as an Android-on-Android virtual machine, with Android guest versions. Its public description does not establish Meta Horizon OS / Quest firmware emulation. Therefore:
- ARSHony can offer a **Quest profile** that starts Virtual Master and configures the intended guest workflow.
- The profile must say **Virtual Master / Android VM**; do not label the guest as Meta Quest OS.
- Quest-specific compositor, controllers, tracking, system services, and OpenXR runtime are unavailable unless separately implemented and verified.
- If Virtual Master does not expose a supported way to embed or stream its guest screen, launch it externally and show a status panel in ARSHony.

Reference: [Virtual Master on Google Play](https://play.google.com/store/apps/details?id=com.clone.android.dual.space).

## 7. Ray-Ban Meta camera mode

Ray-Ban is a separate **wearables camera** profile, not a VR headset profile.

Potential implementation:
- Use Meta Wearables Device Access Toolkit (DAT SDK) only for supported glasses, phone OS versions, regions, and granted permissions.
- Receive camera frames through the official SDK and pass them to ARSHony's camera preview/recording pipeline.
- Display a clear in-app recording indicator (the "virtual lamp"), elapsed time, and a visible Stop control.
- Ask for camera/microphone permissions at the moment they are needed.
- Do not record or stream by default. Obtain consent from people who may be recorded and follow local rules.
- Do not claim to control the glasses' physical LED. The virtual lamp is an ARSHony UI indicator only.

Reference: [Meta Wearables developer FAQ](https://developers.meta.com/wearables/faq/).

## 8. DroidDeck is reserved for Steam Frame

DroidDeck is not a shared backend for all profiles. It is used only for the Steam Frame connection route. The ARSHony Vision-style, Quest-style, and Ray-Ban camera profiles are owned by the ARSHony shell.

Before sending frames or poses to/from a real Steam Frame:
- Confirm the installed DroidDeck version exposes a documented Steam Frame connection/stream interface.
- Define a versioned message format and transport only if that interface permits it.
- Add timestamps, coordinate-system metadata, confidence, and tracking state.
- Validate frame pacing, latency, and recovery after disconnect.
- Do not write to private runtime folders or replace GPU/system libraries.

Suggested message fields:

- `timestamp_ns`
- `source_id`
- `coordinate_space`
- `position_xyz` (only when reliable positional tracking exists)
- `orientation_xyzw`
- `confidence`
- `tracking_state`
- `frame_width`, `frame_height`, `pixel_format`

This is a proposed ARSHony schema, not an existing DroidDeck API.

## 9. Startup sequence

1. Open XR Compatibility Center in **Flat mode**.
2. Select one target profile.
3. Run compatibility checks and show unsupported/missing components.
4. Request only the permissions needed for that profile.
5. Show a summary: source, destination, capture status, tracking mode, and whether the session is local or streamed.
6. User presses **Start in flat mode** or explicitly chooses an available external display mode.
7. Show diagnostics and an always-visible Stop control.
8. On disconnect or permission loss, stop capture and return to the flat launcher.

## 10. Implementation roadmap

- [ ] Add flat-mode XR Compatibility Center UI.
- [ ] Add provider capability descriptors (supported / experimental / unavailable).
- [ ] Add a permission and compatibility preflight.
- [ ] Add session manager and diagnostics.
- [ ] Add flat launcher profile for Virtual Master and verify its supported guest launch/display controls.
- [ ] Add flat launcher profile for iDroid and verify its device requirements and supported guest display controls.
- [ ] Keep visionOS/Quest OS features marked unavailable unless the respective emulator actually provides them.
- [ ] Confirm whether DroidDeck exposes a documented Steam Frame connection interface.
- [ ] Investigate Meta DAT SDK support for the exact Ray-Ban model and region.
- [ ] Add explicit recording indicator and consent flow.
- [ ] Test disconnect, stop, permission revocation, frame pacing, and latency.

## 11. Status vocabulary

- **Implemented** — code exists and has passed a reproducible test on named hardware/software versions.
- **Experimental** — code exists, but reliability or compatibility is not established.
- **Planned** — design only; no working adapter yet.
- **Unavailable** — required API, hardware, permission, or runtime is missing.

Never show "Connected" or "6DoF active" based only on a selected profile. The UI must reflect actual runtime signals.
