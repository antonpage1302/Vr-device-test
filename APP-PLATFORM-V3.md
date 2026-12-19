# ARSHony OS Application Platform v4.0

The platform is loaded by `index.html` through `os-platform-v3.js` (filename retained for compatibility).

## Security Engine v4
- Scans package metadata, HTML, CSS, JavaScript, and decoded `raw_html_b64` before installation.
- Reports suspicious patterns such as dynamic code execution, network APIs, camera access, service workers, dynamic imports, HTML injection APIs, nested frames, WebRTC, and WebAssembly.
- Scanner findings are heuristic warnings, not proof of malware and not a complete static-analysis engine.
- Uses an iframe with a restrictive CSP. Direct `fetch`, XHR, WebSocket, external scripts, remote images, and other network resource loads are blocked inside the app document. Internet access, when explicitly granted, goes through the host-mediated `ARSHony.net.fetch` bridge.
- Keeps apps in a browser iframe sandbox. This is not a native OS security boundary.

## Ed25519 developer identity
- The OS can generate a local Ed25519 keypair.
- The private CryptoKey is stored non-extractably in IndexedDB; the public key and SHA-256 fingerprint can be shared.
- Installed packages can be exported with an Ed25519 signature using the local developer key.
- Trust is pinned by public-key fingerprint. A developer display name or certificate label alone does not establish identity.
- A trusted signing key does not automatically receive elevated permissions. Every app launch still requires explicit permission selection.

## App virtual filesystem
- `ARSHony.fs.list/read/write/remove` provides a simple per-app virtual filesystem backed by IndexedDB.
- Files are namespaced by app ID; one app cannot use this API to read another app's files.
- File writes are limited to 1 MB per file and path traversal is rejected.
- This filesystem is not the host computer's filesystem.

## ROOT and system access policy
There is no browser-level ROOT permission and no mechanism for a web app to elevate itself into Windows, Android, or other host operating-system privileges. A developer signature, including a key belonging to a named developer, never bypasses this rule. If a future native ARSHony service is added, it must use a separate OS permission prompt, narrowly scoped capabilities, and auditable user confirmation. The web runtime must never search for or silently invoke a root helper.

## Current bridge scope
- Internet: host-mediated fetch only, after permission approval.
- P2P: emits `arshony:app-online-send`; a real transport still needs to be connected.
- MCP: guarded placeholder until an authenticated MCP host is configured.
- Camera: requests browser camera permission; it does not implement 6DoF tracking by itself.
- Cardboard: exposes capability state; it does not automatically convert rendering to stereo.

## Testing checklist
1. Serve the OS over HTTPS.
2. Import a test `.ARshsdk` and inspect scanner findings.
3. Verify unsigned, invalid, and untrusted packages do not get automatic permissions.
4. Create a developer keypair and export a signed package.
5. Verify the exported signature and fingerprint on another browser profile.
6. Confirm direct network calls from the app frame fail, while the granted host bridge works.
7. Confirm virtual files persist for one app and remain unavailable to other apps.
