# XR Compatibility Center — ARSHony OS

> Status: architecture proposal and compatibility documentation. The integrations below are not implemented merely by adding this document. Each adapter must be built and tested against the target device and its official SDK/API.

## 1. Goal

XR Compatibility Center is a **flat-mode launcher and diagnostics panel**. It lets the user choose a target ecosystem before starting a session. The launcher itself must stay on the normal 2D phone display: no stereoscopic rendering, headset view, or forced VR mode while configuring.

After the user selects a profile, ARSHony checks prerequisites, shows the planned connection route, and only then offers **Start**. If a required runtime or device is missing, show an unavailable state rather than pretending that interception is working.

## 1.3. Connection & OS Manager

The native ARSHony shell provides a dedicated **Connection & OS Manager**. It is the single place to connect supported devices and accounts, inspect available guest environments, download approved system packages, and manage installed runtimes.

### Main screens

1. **Devices** — paired headsets and external devices, connection state, last seen, supported transport, and disconnect action.
2. **Platforms & accounts** — optional user-authorized connections to Steam and other providers. Each provider has its own adapter and permission scope.
3. **OS Library** — supported guest/runtime packages, version, source, architecture, size, signature/checksum status, and compatibility notes.
4. **Downloads** — progress, pause/resume, retry, integrity verification, and cleanup of incomplete files.
5. **Installed systems** — installed runtime/guest version, storage use, update availability, backup/export options where supported, start/stop.
6. **Connection guide** — step-by-step instructions generated for the selected device and connection method.

### Device connection workflow

Use a provider adapter per platform; do not pretend there is one universal XR connection protocol.

**Steam Frame**
1. Open ARSHony -> Connection & OS Manager -> Devices -> Add device -> Steam Frame.
2. Follow the official Steam Frame pairing/connection flow shown by the supported Steam software or device.
3. Confirm both endpoints are on a supported network or cable path, then approve the pairing on the device.
4. ARSHony checks whether the documented DroidDeck integration is installed and compatible.
5. Show Connected / Not detected / Unsupported / Permission required with diagnostics.
6. Open the Game Hub and launch only titles whose Steam Frame route is verified. DroidDeck is reserved for this route.

**Meta Quest**
1. Open Devices -> Add device -> Meta Quest.
2. Choose only a connection method officially supported by the installed Meta software and the Quest device.
3. Complete pairing and any permission prompts on the headset itself.
4. ARSHony records the device model and available supported capabilities; it must not claim that a Quest guest OS is running on the phone.
5. Quest catalog entries remain discoverable even when no headset is connected, but launch is disabled until a supported Quest route is available.

**iDroid / iPadOS guest**
1. Open Systems -> iDroid -> Compatibility check.
2. Verify device architecture, kernel/runtime prerequisites, memory, free storage, and the exact iDroid release's supported firmware/device profile.
3. Install only the official compatible iDroid package through its documented installation flow.
4. Start the guest and open supported apps in ARSHony's floating-window workspace.
5. If the current iDroid release does not support the device/profile, show Unsupported instead of offering a forced install.

**Virtual Master / Horizon OS target**
1. Open Systems -> Horizon OS target -> Compatibility check.
2. Check whether the installed Virtual Master version explicitly supports importing and booting the required custom guest image.
3. If that capability is not documented and verified, mark the profile **Unavailable / experimental**. Do not substitute a stock Android guest and label it Horizon OS.
4. Keep the profile disabled until a verified boot method, guest image format, and required Meta system services are available.

**Ray-Ban camera profile**
1. Open Devices -> Add device -> Ray-Ban.
2. Connect only through Meta's official supported device-access tooling and user-approved permissions.
3. Show available camera capabilities and permission state.
4. The ARSHony recording lamp is an in-app status indicator; it does not claim to control the physical glasses LED.

### Secure OS and runtime download shell

The OS Library downloader is a controlled package manager, not a general-purpose ISO downloader.

**Allowed sources**
- Official project release pages and repositories for open-source runtimes.
- Official vendor distribution endpoints and documented package registries.
- User-selected local packages, only after displaying a clear warning and performing available integrity checks.

**Required download/install sequence**
1. Resolve the package from an allowlisted official source and display publisher, version, architecture, file size, and license.
2. Check device compatibility and available storage before downloading.
3. Download to a temporary staging directory; support pause/resume where the server supports range requests.
4. Verify a signed manifest or cryptographic checksum published independently by the official source. Prefer signed metadata (for example, a verified release signature); a checksum downloaded from the same untrusted mirror is not sufficient by itself.
5. Reject mismatched, unsigned-required, truncated, or unexpected file types. Never silently install.
6. Display the exact package, permissions, storage impact, and guest/runtime changes. Require the user to confirm installation.
7. Install through the provider's documented API/import mechanism. Do not write into another app's private storage or bypass Android package protections.
8. Record version, source, verification result, timestamp, and install status in the local system log.
9. Keep the previous working version where supported; provide rollback/uninstall only through documented mechanisms.

**Safety and integrity rules**
- HTTPS transport is required; certificate errors stop the download.
- Enforce source allowlists, redirect limits, file-size limits, and archive path validation.
- Reject path traversal, unexpected nested executables, and packages whose declared type does not match their contents.
- Do not execute scripts or binaries embedded in guest images on the Android host.
- Do not download proprietary firmware, paid operating systems, or copyrighted game images from unofficial mirrors.
- Never request or store platform passwords. Use official sign-in/authorization pages and keep tokens in platform-approved secure storage; request the minimum permissions.
- A package being downloadable does not mean it is bootable on this device. Compatibility must be a separate verified state.

### Implementation interfaces

Define stable internal interfaces so each provider can be implemented independently:

- `DeviceAdapter`: discover, pair, connect, disconnect, capabilities, diagnostics.
- `CatalogAdapter`: search/list metadata, platform identity, store URL, ownership only when officially exposed.
- `RuntimeAdapter`: compatibility check, install/import, start, stop, status, logs.
- `PackageSource`: resolve metadata, download, verify signature/checksum, cancel/resume.
- `SharedWorkspaceAdapter`: explicit import/export or documented shared-folder access.

All adapters return structured capability and error states. Unsupported operations must return `unsupported`, not fake success.

### Suggested delivery order

1. Build the native Connection & OS Manager UI with mock adapter data and clear status states.
2. Implement the secure download queue, manifest model, checksum verification, and audit log.
3. Add local file import/export using Android's user-approved document picker.
4. Add one provider adapter at a time, beginning with a connection method that is publicly documented and testable.
5. Integrate the Game Hub catalog after account authorization and platform launch routes are verified.
6. Enable experimental guest OS profiles only after a real device compatibility test.

## 1.2. Unified XR Game Hub

ARSHony OS includes one unified game and app discovery center for supported XR ecosystems. Its purpose is to bring catalog entries from multiple platforms into one searchable library, while preserving each title's original platform, ownership, launch requirements, and compatibility status.

### Catalog sources

- **Meta Quest:** show titles from sources and account integrations that Meta officially permits. Do not scrape private endpoints or bypass store authentication.
- **Steam / Steam Frame:** discover Steam library titles through supported Steam account/library interfaces. Mark which titles are confirmed compatible with the user's Steam Frame connection and runtime.
- **ARSHony Native:** show games installed or published for the native ARSHony environment.
- **iDroid / iPadOS:** optionally list compatible apps where the guest runtime and app licensing permit it. Do not imply that iPad apps are Quest or Steam games.

### One library, separate launch routes

Each catalog item should have a normalized record with title, artwork, source platform, app/game type, ownership or install state (when available), compatibility status, required runtime, and a launch action. Keep platform-specific IDs and store links so that aggregation does not merge unrelated editions of the same title.

Selecting a title opens its details page and routes launch to the appropriate supported environment:
- Quest title -> compatible Quest device/runtime route.
- Steam title -> Steam / Steam Frame route, using DroidDeck only for its documented Steam Frame connection role.
- Native title -> ARSHony native app runtime.
- iDroid title -> iDroid guest, only if supported by that guest.

The hub must distinguish **Available**, **Installed**, **Owned**, **Compatible**, **Requires device**, and **Unsupported / unverified**. These are separate facts; never infer ownership or compatibility merely because a title appears in search results.

### Search and recommendation behavior

Provide one search field, filters by platform/type/compatibility, favorites, recently launched titles, and a cross-platform details view. De-duplicate only when the same product identity is verified; otherwise show separate platform editions. If a catalog source is disconnected or unavailable, explain that its results may be incomplete.

### Platform and legal boundaries

Use official APIs, user-authorized account connections, public store pages, and documented device protocols. Do not collect passwords, scrape authenticated private APIs, copy protected game files, bypass DRM, or launch titles without the required license and platform authorization. The hub is a discovery and routing layer; it does not make a game cross-platform or emulate a console/headset by itself.

## 1.1. Native ARSHony OS environment

ARSHony OS is also its own operating environment. It is not just a launcher for external guest systems. The native environment is the default destination after the flat startup screen:

- **Flat startup menu -> Open ARSHony OS -> Native ARSHony desktop/home environment.**
- The native environment contains its own app launcher, file manager, settings, multitool/utility center, and session manager.
- Virtualized profiles (Virtual Master/Horizon OS target and iDroid/iPadOS target) are optional separate sessions launched from the native environment.
- Steam Frame remains a separate external-device route through DroidDeck; Ray-Ban camera tools remain native ARSHony features.

### Shared folder / common workspace

Provide an ARSHony-managed shared workspace for moving user-selected files between the native ARSHony environment and guest systems, where each guest runtime supports a documented file-sharing mechanism.

- The shared workspace is a logical folder managed by ARSHony, not unrestricted access to Android's private app directories.
- Use Android's Storage Access Framework or another user-approved document provider for host-side file selection.
- For each guest, implement a separate file-sharing adapter using that guest runtime's documented shared-folder/import/export feature.
- If a guest has no supported shared-folder API, offer explicit import/export through the system file picker instead of claiming live shared-folder access.
- Show clear read/write permissions and which guest can access the selected files.
- Never expose private app data, credentials, or unrelated files to a guest VM.

The multitool center can include file transfer, archive inspection, session status, resource monitoring, logs, and compatibility checks. Each tool must operate through documented OS APIs and user-granted permissions.

## 2. Flat launch screen

The launcher has a **Boot profile** selector, not a VR-first screen. It configures the requested guest environment while the phone remains in normal flat mode. The first/default action is **Open ARSHony OS**; guest VM profiles are secondary actions inside the native shell. Suggested screen:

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

## 5. iPadOS guest via iDroid, presented in a Vision-style workspace

The intended route is **ARSHony flat launcher -> iDroid -> iPadOS/iPad guest -> app windows presented in an ARSHony spatial workspace**. The user wants iPad-style apps arranged like floating Vision Pro windows. The visual workspace belongs to ARSHony; it is not the actual visionOS compositor.

- Select an iPad device/firmware profile only if the installed iDroid release explicitly provides it. iDroid's public project describes running Apple OS user space on Android and installing compatible unencrypted app packages; device profiles and app compatibility are release-specific.
- ARSHony should start iDroid only through a supported Android app-launch route. To show the guest inside ARSHony, iDroid must expose a supported display/stream API. If it does not, launch iDroid as a separate app and keep ARSHony's session controls in its own panel; do not capture private app surfaces.
- Use an iPad-like flat window layout: resizable app panels, focus, minimize/restore, and a shared spatial-style desktop. This is an ARSHony presentation layer around the guest display, not a claim that iPadOS itself has visionOS spatial APIs.
- Do not label the guest as visionOS or claim Apple Vision Pro eye tracking, hand tracking, or compositor services.

Compatibility note: iDroid's requirements are substantial and GPU/device support is selective. Its current README describes an ARM64 Android host, supported kernel/CPU features, memory and storage requirements, and supported GPU checks. Run the installed build's own compatibility test before enabling Start. References: [iDroid project](https://github.com/tiann/iDroid), [iDroid releases](https://github.com/tiann/iDroid/releases).

## 6. Horizon OS guest boot profile via Virtual Master

The intended route is **ARSHony flat launcher -> Virtual Master -> Horizon OS guest boot -> Horizon-style app environment**. The user specifically wants a full guest-system boot, not merely launching ordinary Android apps inside a cloned phone.

Important implementation boundary: Virtual Master's public product information currently lists its own Android guest images (Android 4.2.2 through 12.1.0) and does not document importing or booting a Meta Horizon OS image. Horizon OS is based on AOSP, but it also includes Meta-specific services, spatial window management, compositor, input, and device integrations. An ordinary Android guest is not automatically a Horizon OS guest.

Therefore:
- Keep **Horizon OS / Virtual Master** as the requested target profile in ARSHony's flat launcher.
- Before marking it runnable, verify that the exact Virtual Master version supports a compatible custom guest image / boot method. If it only supports its built-in Android versions, show **Not supported by this VM build** and do not fake a Horizon OS boot.
- If Virtual Master cannot boot the required guest image, a separate compatible VM backend or a purpose-built Horizon OS-compatible environment would be required. Do not silently substitute stock Android and call it Horizon OS.
- Even if the Horizon OS guest boots, Quest-specific hardware services (head tracking, controllers, compositor, passthrough, store/account services) must be individually tested. A phone VM cannot be assumed to reproduce Quest hardware.
- If guest display capture/embedding is unavailable, launch the VM externally and keep the ARSHony controls in the flat launcher.

References: [Virtual Master supported guest systems](https://www.virtualmaster.app/), [Meta Horizon OS architecture](https://developers.meta.com/vr/essentials/quick-start/).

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
- [ ] Implement the native ARSHony OS desktop/home environment and multitool center.
- [ ] Implement an ARSHony-managed shared workspace with explicit import/export adapters for each supported guest.
- [ ] Add flat launcher profile for Virtual Master with a Horizon OS guest boot capability check; do not substitute stock Android.
- [ ] Add flat launcher profile for iDroid with an iPadOS/iPad guest profile check and guest-display integration check.
- [ ] Build ARSHony's Vision-style floating-window presentation layer around a supported iDroid guest display.
- [ ] Keep Quest-specific hardware services and actual visionOS features marked unavailable unless the guest/runtime provides them.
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
