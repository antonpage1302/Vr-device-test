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

ARSHony should not try to hook arbitrary apps, read private process memory, inject code, or copy files into another runtime. Use documented APIs, user-granted permissions, and explicit adapters.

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
    |-- DroidDeck bridge (future; API must be confirmed)
    |-- Meta Wearables DAT SDK (supported glasses only)
    |-- Meta Quest OpenXR app/runtime (actual Quest-compatible environment)
    |-- visionOS app / supported remote display path
    |-- Steam Frame connection path (actual headset)
```

"Intercept" in this project means receiving frames or tracking data through a permitted camera/API/stream interface. It does **not** mean intercepting encrypted traffic, bypassing platform protections, capturing another app's private surface, or taking control of a headset OS.

## 4. Steam Frame

Steam Frame is a standalone SteamOS-based headset with its own ARM64 hardware and inside-out tracking. It is not a phone-side emulator profile.

Supported design direction:
- Detect or manually select a real Steam Frame device.
- Connect only through a documented streaming, pairing, or developer interface when available.
- Treat Steam Frame's own tracking and display pipeline as authoritative.
- ARSHony may provide a companion dashboard or content endpoint if the official interface permits it.
- Keep a separate "SteamVR via DroidDeck + Cardboard" profile. Do not label it Steam Frame emulation.

Do not claim Steam Frame emulation or driver-level integration until an official interface is identified and tested.

Reference: [Valve Steam Frame](https://store.steampowered.com/hardware/steamframe).

## 5. visionOS / Apple Vision Pro and iDroid

This profile is a **compatibility concept**, not a claim that iDroid can run visionOS.

Before implementing an iDroid adapter, verify the exact iDroid project, supported host OS, guest OS, virtualization method, and documented input/output APIs. The name "iDroid" alone is not enough to establish that it can boot macOS, iPadOS, or visionOS.

Possible safe integration paths:
- A native visionOS companion app built with Apple's supported development tools.
- A supported remote-display or streaming session, if the target device and app expose one.
- A flat preview inside ARSHony that displays ARSHony's own content.

Do not promise that a macOS/iPadOS virtual machine can become an Apple Vision Pro emulator. visionOS is a distinct platform and requires compatible runtime capabilities and hardware APIs.

## 6. Meta Quest and VM Master

Meta Quest uses Meta's Android-based Horizon OS platform and Quest-specific runtime services. A generic VM named VM Master, or an iPadOS/macOS guest, does not automatically provide a Quest runtime.

Implementation options:
1. **Real Quest device:** build or connect an app using the supported Meta Quest / OpenXR development path.
2. **Android test environment:** use a documented Android-compatible test setup for app UI and non-headset logic only. Mark headset services, tracking, controllers, and compositor as unavailable unless actually provided.
3. **ARSHony flat preview:** show the app or scene in a normal 2D window without claiming Quest OS emulation.

Do not launch a Quest system image inside a macOS/iPadOS VM unless the virtualization vendor explicitly documents support for that guest and the required Quest runtime. Do not bypass platform checks or copy proprietary OS components.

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

## 8. DroidDeck bridge

Keep DroidDeck as its own provider profile. The current SteamVR/Cardboard guide describes a planned Tracking Bridge, not a finished bridge.

Before sending frames or poses:
- Confirm the installed DroidDeck version exposes a documented input/stream/driver interface.
- Define a versioned message format and transport.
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
- [ ] Confirm DroidDeck's public bridge interface before implementing its adapter.
- [ ] Identify the exact iDroid project and verify its documented capabilities.
- [ ] Build a real-device Meta Quest/OpenXR test path.
- [ ] Investigate Meta DAT SDK support for the exact Ray-Ban model and region.
- [ ] Add explicit recording indicator and consent flow.
- [ ] Test disconnect, stop, permission revocation, frame pacing, and latency.

## 11. Status vocabulary

- **Implemented** — code exists and has passed a reproducible test on named hardware/software versions.
- **Experimental** — code exists, but reliability or compatibility is not established.
- **Planned** — design only; no working adapter yet.
- **Unavailable** — required API, hardware, permission, or runtime is missing.

Never show "Connected" or "6DoF active" based only on a selected profile. The UI must reflect actual runtime signals.
