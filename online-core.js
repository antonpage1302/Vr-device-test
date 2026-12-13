/**
 * ARSHony Online Core — lightweight browser P2P layer.
 * No database, account system, or relay server is included.
 *
 * Cross-device setup requires a signaling transport to exchange SDP/ICE.
 * For the first prototype, offers/answers can be exchanged manually with
 * createOffer()/acceptOffer()/acceptAnswer(). A TURN relay may be needed
 * on restrictive networks; STUN alone cannot guarantee connectivity.
 */
export class ARSHonyOnlineCore extends EventTarget {
  constructor({
    peerId = crypto.randomUUID(),
    displayName = "Player",
    stunServers = [{ urls: "stun:stun.l.google.com:19302" }],
    maxPeers = 6,
    poseRate = 20,
    signaling = null
  } = {}) {
    super();
    this.peerId = peerId;
    this.displayName = String(displayName).slice(0, 24);
    this.maxPeers = Math.max(1, Math.min(8, maxPeers));
    this.poseInterval = 1000 / Math.max(5, Math.min(30, poseRate));
    this.signaling = signaling;
    this.peers = new Map();
    this.roomId = null;
    this.lastPoseAt = 0;
    this.closed = false;
    this.pcConfig = { iceServers: stunServers };
  }

  emit(type, detail = {}) {
    this.dispatchEvent(new CustomEvent(type, { detail }));
  }

  async createOffer(remoteId) {
    this.#assertOpen();
    const peer = this.#makePeer(remoteId, true);
    const offer = await peer.pc.createOffer();
    await peer.pc.setLocalDescription(offer);
    await this.#waitForIce(peer.pc);
    return {
      from: this.peerId,
      to: remoteId,
      roomId: this.roomId,
      description: peer.pc.localDescription
    };
  }

  async acceptOffer(packet) {
    this.#assertPacket(packet, "offer");
    const remoteId = packet.from;
    const peer = this.#makePeer(remoteId, false);
    await peer.pc.setRemoteDescription(packet.description);
    const answer = await peer.pc.createAnswer();
    await peer.pc.setLocalDescription(answer);
    await this.#waitForIce(peer.pc);
    return {
      from: this.peerId,
      to: remoteId,
      roomId: packet.roomId || null,
      description: peer.pc.localDescription
    };
  }

  async acceptAnswer(packet) {
    this.#assertPacket(packet, "answer");
    const peer = this.peers.get(packet.from);
    if (!peer) throw new Error("Unknown peer for this answer");
    await peer.pc.setRemoteDescription(packet.description);
    return true;
  }

  async connectWith(remoteId, offerPacket) {
    // Convenience method for the side receiving an offer.
    const answer = await this.acceptOffer(offerPacket);
    this.emit("signal", { packet: answer });
    return answer;
  }

  #makePeer(remoteId, createChannel) {
    if (!remoteId || remoteId === this.peerId) throw new Error("Invalid peer ID");
    if (this.peers.has(remoteId)) return this.peers.get(remoteId);
    if (this.peers.size >= this.maxPeers) throw new Error("Room is full");

    const pc = new RTCPeerConnection(this.pcConfig);
    const peer = { id: remoteId, pc, channel: null, lastSeen: Date.now() };
    this.peers.set(remoteId, peer);

    pc.ondatachannel = event => this.#attachChannel(peer, event.channel);
    pc.onconnectionstatechange = () => {
      this.emit("peerstate", { peerId: remoteId, state: pc.connectionState });
      if (["failed", "closed"].includes(pc.connectionState)) this.#dropPeer(remoteId);
    };
    pc.oniceconnectionstatechange = () => {
      if (pc.iceConnectionState === "failed") this.emit("connectionwarning", {
        peerId: remoteId,
        message: "Direct connection failed; this network may require a TURN relay."
      });
    };

    if (createChannel) this.#attachChannel(peer, pc.createDataChannel("arshony", {
      ordered: false,
      maxRetransmits: 1
    }));
    return peer;
  }

  #attachChannel(peer, channel) {
    peer.channel = channel;
    channel.onopen = () => this.emit("peeropen", { peerId: peer.id });
    channel.onclose = () => this.emit("peerclose", { peerId: peer.id });
    channel.onmessage = event => this.#receive(peer, event.data);
  }

  #receive(peer, raw) {
    if (typeof raw !== "string" || raw.length > 12000) return;
    let packet;
    try { packet = JSON.parse(raw); } catch { return; }
    if (!packet || typeof packet.type !== "string") return;
    peer.lastSeen = Date.now();

    if (packet.type === "pose") {
      const p = packet.pose;
      if (!p || !this.#validPose(p)) return;
      this.emit("pose", { peerId: peer.id, pose: p, receivedAt: performance.now() });
    } else if (packet.type === "event") {
      if (typeof packet.name !== "string" || packet.name.length > 40) return;
      this.emit("remoteevent", {
        peerId: peer.id,
        name: packet.name,
        data: packet.data ?? null
      });
    } else if (packet.type === "hello") {
      this.emit("peerinfo", {
        peerId: peer.id,
        displayName: String(packet.displayName || "Player").slice(0, 24)
      });
    }
  }

  sendPose(pose) {
    const now = performance.now();
    if (now - this.lastPoseAt < this.poseInterval || !this.#validPose(pose)) return false;
    this.lastPoseAt = now;
    return this.#broadcast({ type: "pose", pose });
  }

  sendEvent(name, data = null) {
    if (typeof name !== "string" || name.length > 40) return false;
    return this.#broadcast({ type: "event", name, data });
  }

  announce() {
    return this.#broadcast({
      type: "hello",
      displayName: this.displayName
    });
  }

  #broadcast(packet) {
    const raw = JSON.stringify(packet);
    if (raw.length > 12000) return false;
    let sent = false;
    for (const peer of this.peers.values()) {
      if (peer.channel?.readyState === "open" && peer.channel.bufferedAmount < 64000) {
        peer.channel.send(raw);
        sent = true;
      }
    }
    return sent;
  }

  #validPose(p) {
    const finiteVec = v => Array.isArray(v) && v.length >= 3 &&
      v.slice(0, 3).every(n => Number.isFinite(n) && Math.abs(n) < 10000);
    return finiteVec(p.head?.position) &&
      finiteVec(p.head?.rotation) &&
      finiteVec(p.leftHand?.position) &&
      finiteVec(p.leftHand?.rotation) &&
      finiteVec(p.rightHand?.position) &&
      finiteVec(p.rightHand?.rotation);
  }

  #assertPacket(packet, kind) {
    this.#assertOpen();
    if (!packet || !packet.from || !packet.description ||
        !["offer", "answer"].includes(packet.description.type) ||
        (kind === "offer" && packet.description.type !== "offer") ||
        (kind === "answer" && packet.description.type !== "answer")) {
      throw new Error("Invalid WebRTC signaling packet");
    }
    if (packet.to && packet.to !== this.peerId) throw new Error("Packet belongs to another peer");
  }

  #waitForIce(pc, timeout = 7000) {
    if (pc.iceGatheringState === "complete") return Promise.resolve();
    return new Promise(resolve => {
      const done = () => {
        if (pc.iceGatheringState === "complete") {
          pc.removeEventListener("icegatheringstatechange", done);
          clearTimeout(timer);
          resolve();
        }
      };
      const timer = setTimeout(() => {
        pc.removeEventListener("icegatheringstatechange", done);
        resolve();
      }, timeout);
      pc.addEventListener("icegatheringstatechange", done);
    });
  }

  #dropPeer(id) {
    const peer = this.peers.get(id);
    if (!peer) return;
    try { peer.channel?.close(); } catch {}
    try { peer.pc.close(); } catch {}
    this.peers.delete(id);
    this.emit("peerleave", { peerId: id });
  }

  #assertOpen() {
    if (this.closed) throw new Error("ARSHony Online Core is closed");
  }

  close() {
    if (this.closed) return;
    this.closed = true;
    for (const id of [...this.peers.keys()]) this.#dropPeer(id);
    this.emit("closed");
  }
}

/**
 * Small same-origin tab helper for local development only.
 * BroadcastChannel is NOT internet signaling and does not connect devices
 * across networks. Use your own WebSocket signaling adapter for that.
 */
export function createLocalTabSignaling(channelName = "arshony-p2p-dev") {
  const channel = new BroadcastChannel(channelName);
  const listeners = new Set();
  channel.onmessage = event => listeners.forEach(fn => fn(event.data));
  return {
    send(packet) { channel.postMessage(packet); },
    subscribe(fn) {
      listeners.add(fn);
      return () => listeners.delete(fn);
    },
    close() { listeners.clear(); channel.close(); }
  };
}
