# ARSHony Online — live room prototype

The online panel is integrated into `3.12.html` on `feature/arshony-p2p-core`.

## Try it

1. Open the branch's GitHub Pages preview (or serve `3.12.html` over HTTPS).
2. Open **🌐 Онлайн** on two devices.
3. Enter the same room code on both devices and different player names.
4. Press **Создать / войти** on both. Allow a few seconds for PeerJS signaling and WebRTC ICE.
5. Remote player figures and hand/head pose updates appear in the scene. Press **Отключиться** to leave.

## Network design

- PeerJS Cloud is used as the signaling broker to exchange WebRTC connection setup messages.
- Pose packets are sent over WebRTC DataConnections directly between browsers (P2P); PeerJS does not relay the continuous pose stream.
- Google STUN is configured. Some carrier, school, or restrictive Wi-Fi networks may block direct connectivity; those networks need a TURN relay, which is not configured in this prototype.
- Rooms use a short room-code hash and six deterministic peer slots. This is a small prototype, not secure room access control.

## Current scope and limitations

- Shared room join/leave and player-name handshake.
- Live head orientation and two hand anchor updates.
- Procedural full-body placeholder figures (head, torso, arms, legs).
- Maximum six peers per room.
- No persistent accounts, friend graph, invites, moderation, authoritative game state, or private-room security yet.
- The current avatar renderer is a lightweight canvas placeholder, not a skinned 3D character model. The next integration pass should replace it with the OS's 3D mesh renderer and map world-space poses consistently.
- The online layer is available from the ARSHony OS shell, so The Rag and The Life Game can use the same room connection. Game-specific state synchronization still needs to be added to each app.

This is an early live-network prototype. Test with two devices on different networks before treating it as production-ready.
