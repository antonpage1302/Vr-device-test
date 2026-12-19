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


## ARSHony System Runtime v1.0

`arshony-system-runtime.js` adds a Linux-style virtual filesystem and an owner/admin console to the browser runtime.

### Virtual filesystem
- Provides ARSHony-owned paths such as `/etc`, `/bin`, `/system`, `/apps`, `/home`, `/var`, and `/root`.
- Files are stored in the existing ARSHony IndexedDB database under a separate `system:vfs:` namespace.
- These paths are virtual and do not map to Android host files, partitions, or protected system directories.
- `/root/root.js` is seeded with the `RTOO` protocol marker. The marker requests ARSHony virtual-admin integration; it is not an Android privilege escalation command.

### Virtual ROOT / admin mode
- The System console asks the user to explicitly approve ARSHony-scoped capabilities.
- Capabilities cover virtual system file read/write, installed app source editing, and ARSHony UI theme updates.
- Admin mode is an in-session owner tool. It does not grant Android/Linux kernel ROOT and cannot access the host filesystem.
- The developer ID `Тимофа` is metadata only. Trust still depends on cryptographic key verification; a text label is never an authentication secret.

### Live editing
- The system editor can save virtual HTML/CSS/JS files.
- `/system/ui/theme.css` is applied to the current ARSHony page immediately after saving.
- Installed app HTML/CSS/JS can be edited through the App Platform API. If the app is running, its isolated iframe is rebuilt with the updated source without restarting the whole ARSHony shell.
- Editing package source invalidates its previous package signature. The app must be signed again before it can be treated as an unmodified signed package.
- The system JavaScript preview runs in a sandboxed iframe. Arbitrary system JS is not evaluated in the host page.

### Limitations
- This is a browser-based system runtime prototype. It does not implement an Android bootloader, native system daemon, kernel module, or real ROOT provider.
- A real Android integration requires a native ARSHony service and a documented, user-approved interface to the underlying platform.
