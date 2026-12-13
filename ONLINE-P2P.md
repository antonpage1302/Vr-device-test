# ARSHony Online Core (P2P prototype)

This is the shared networking layer planned for ARSHony OS, The Rag, and The Life Game.
It is intentionally separate from `3.12.html` so the stable Pages build is not changed.

## What is included

- Browser WebRTC peer connections and DataChannels.
- Small-mesh rooms (default maximum: 6 peers).
- Head + left/right hand pose packets, rate-limited to 20 updates/second.
- Basic remote events and peer lifecycle events.
- Input validation and bounded message sizes.
- Optional BroadcastChannel helper for testing between tabs on the same origin.

## Important networking limitation

WebRTC is peer-to-peer for the actual game data, but browsers still need a signaling path
to exchange connection offers and answers. This prototype supports manual SDP exchange
and is ready to be connected to a WebSocket signaling service. STUN helps discover network
routes; some networks require a TURN relay. No public room directory, account system,
friend list, or matchmaking server is included yet.

## Basic use

```js
import { ARSHonyOnlineCore } from "./online-core.js";

const online = new ARSHonyOnlineCore({
  displayName: "Player",
  maxPeers: 6,
  poseRate: 20
});

online.addEventListener("pose", event => {
  const { peerId, pose } = event.detail;
  // Apply pose to that player's remote avatar.
});

online.addEventListener("peeropen", event => {
  console.log("Connected:", event.detail.peerId);
});

// Player A creates an offer for Player B.
// Exchange the returned JSON packet with B using a signaling channel or manually.
const offerPacket = await online.createOffer("PLAYER_B_ID");

// Player B:
const answerPacket = await onlineB.acceptOffer(offerPacket);

// Send answerPacket back to A, then on Player A:
await online.acceptAnswer(answerPacket);

// Send a normalized tracking pose from the ARSHony render loop:
online.sendPose({
  head: { position: [0, 1.6, 0], rotation: [0, 0, 0] },
  leftHand: { position: [-0.3, 1.2, -0.2], rotation: [0, 0, 0] },
  rightHand: { position: [0.3, 1.2, -0.2], rotation: [0, 0, 0] }
});

// Disconnect cleanly when leaving the room:
online.close();
```

## Planned integration

1. Add an Online panel to ARSHony OS settings/home.
2. Connect the same core instance to The Rag and The Life Game.
3. Map existing camera/head and MediaPipe hand tracking to the pose format.
4. Add procedural torso/leg animation locally from head and hand motion.
5. Add a signaling service and optional TURN configuration for internet matchmaking.

Do not put private server credentials in this browser module. Any future signaling service
must validate room membership and rate-limit connection requests.
