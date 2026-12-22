# ARSHony Browser VR

Standalone browser-first rebuild prototype at `browser-os.html`.

## Included
- Single browser app surface with two eye viewports and a curved dome frame.
- MediaPipe Hands tracking for up to two hands.
- Transparent landmark-based glove rendering.
- Pinch gesture detection and best-effort same-origin page input forwarding.
- DeviceOrientation head rotation plus a 15-frame camera-difference history for a damped relative motion estimate.

## Important browser limits
- A browser cannot display one live cross-origin iframe in two independent eye viewports from one DOM node. This prototype uses two iframe viewports loading the same URL so each eye gets a full page.
- Cross-origin iframe security prevents injecting synthetic clicks/keyboard events into arbitrary websites. Same-origin click forwarding is best-effort; keyboard/gamepad support depends on the embedded site and browser focus.
- The 15-frame image-change estimate is not true metric 6DoF or SLAM. A monocular camera without depth/visual-inertial calibration cannot reliably recover absolute translation. Orientation comes from DeviceOrientation where supported.
- Some websites block iframe embedding using CSP or X-Frame-Options.

Open on GitHub Pages: `/browser-os.html`. Serve over HTTPS and grant camera/orientation permissions.
