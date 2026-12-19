# ARSHony SDK Studio

ARSHony SDK Studio is bundled into index.html through sdk/arshony-sdk-studio.js.

## On-device workflow
1. Open ARSHony OS, then open the ARSHony desktop panel.
2. Choose SDK Studio.
3. Edit project metadata, HTML, CSS and JavaScript.
4. Keep permissions disabled unless the app actually needs them.
5. Use Preview to test the UI in a sandboxed iframe.
6. Build an .ARshsdk package.
7. Open Приложения (Application Platform) and import the package. The platform scans it, verifies an optional Ed25519 signature, and asks for permissions on each launch.

## Package compatibility
The builder emits the ARSHSDK_V3 package format accepted by Application Platform v4:
- magic: ARSHSDK_V3
- sdk_version: 4.0.0
- meta: app name, package ID, version and developer
- permissions.declared: explicit capability booleans
- payload.body_markup, payload.styles_css, payload.logic_js: app source

Ed25519 signing is handled by the platform after import. The signing key is generated locally and stored as a non-extractable CryptoKey in IndexedDB where supported.

## Included tools
- Paint: touch/pointer drawing and PNG export.
- Cat: local virtual pet with mood, food and energy stats.
- Terminal: read-only simulated shell commands (help, ls, ps, sysinfo, etc.).
- System Tools: virtual process list, demo service state, quick settings and event log.
- Virtual ROOT: system-tool actions require an active root session in the ARSHony virtual account panel.

## Security boundary
This is a browser-based OS prototype. Virtual ROOT administers only ARSHony-managed virtual data. It is not Android ROOT, does not expose Android passwords, does not execute arbitrary host shell commands, and does not modify Android partitions. A real Android bridge requires a separately built native service, Android permission prompts, and user-approved capabilities.

The package scanner is heuristic and cannot guarantee that an app is safe. Review imported code and grant only necessary permissions.