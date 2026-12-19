# ARSHony OS Application Platform v3.0

This platform is integrated into `index.html` through `os-platform-v3.js`.

## Included
- Import and install `.ARshsdk` JSON packages with schema and size checks.
- IndexedDB package registry and per-app data namespace.
- Per-launch permission prompt. No permission is silently granted.
- Ed25519 package signature verification using the public key embedded in the package.
- SHA-256 public-key fingerprint trust list stored locally on this device.
- App launch in a separate `iframe sandbox` without `allow-same-origin`, plus a restrictive Content Security Policy.
- Host-mediated APIs exposed as `window.ARSHony`: `net.fetch`, `storage.get/set`, `online.send`, `ar.requestCamera`, and `mcp.listTools`.

## Package format
The importer accepts `magic: "ARSHSDK_V3"` and the payload fields `body_markup`, `styles_css`, and `logic_js`. The signed canonical JSON contains `magic`, `sdk_version`, `built_at`, `meta`, `permissions`, `arshony_capabilities`, and `payload`, with recursively sorted object keys. The signature object must use `algorithm: "Ed25519"`, a Base64 raw Ed25519 `public_key`, and a Base64 `digest` containing the signature bytes.

## Important compatibility and security notes
- The supplied Python SDK v3.0 currently emits HMAC-SHA256 signatures, not Ed25519. Those packages are therefore shown as unsigned/untrusted by this OS runtime. Do not silently treat a developer-name string or a matching key ID as proof of identity.
- Trusting a key pins its SHA-256 fingerprint locally. Verify the fingerprint with the developer through an independent channel before trusting it.
- The iframe/CSP boundary is a browser sandbox, not a native OS security boundary. Browser extensions, browser vulnerabilities, and overly broad network policies are outside this layer's control.
- Internet permission permits web connections. The runtime cannot safely guarantee that every remote endpoint is benign.
- P2P currently emits the host event `arshony:app-online-send`; it is a bridge hook, not a complete network transport.
- MCP currently exposes a guarded discovery placeholder. A configured, authenticated MCP host transport still needs to be connected.
- Camera permission requests browser camera access; it does not implement 6DoF tracking itself. Existing AR OS tracking code remains responsible for tracking.
- Cardboard permission is exposed to the app; it does not automatically convert an app's rendering into stereo.

## Testing checklist
1. Open the ARSHony OS page over HTTPS.
2. Open **Приложения** and import a valid `.ARshsdk` package.
3. Confirm an unsigned package does not receive automatic permissions.
4. Launch it and grant only the permissions it needs.
5. Verify local storage is scoped by app ID.
6. Close and relaunch the app; verify package metadata and permission prompts remain available.
7. Test on desktop and Android browsers. Camera access requires HTTPS and browser permission.

