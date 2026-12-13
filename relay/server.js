const http = require("http");
const WebSocket = require("ws");

const PORT = process.env.PORT || 10000;
const rooms = new Map();
const server = http.createServer((req,res)=>{
  res.writeHead(200,{"content-type":"application/json","access-control-allow-origin":"*"});
  res.end(JSON.stringify({service:"ARSHony signaling relay",rooms:rooms.size}));
});
const wss = new WebSocket.Server({server});
const send=(ws,data)=>{if(ws && ws.readyState===WebSocket.OPEN) ws.send(JSON.stringify(data));};
const cleanRoom=room=>{
  if(!room) return;
  if(room.host.readyState!==WebSocket.OPEN || room.clients.size===0) {
    if(room.host.readyState!==WebSocket.OPEN) {
      for(const c of room.clients.values()) send(c.ws,{type:"room-closed",reason:"Host disconnected"});
      rooms.delete(room.code);
    }
  }
};
wss.on("connection",ws=>{
  ws.isAlive=true;
  ws.on("pong",()=>ws.isAlive=true);
  ws.on("message",raw=>{
    let m; try{m=JSON.parse(raw.toString())}catch{return}
    if(!m || typeof m.type!=="string") return;
    if(m.type==="create"){
      const code=String(m.room||"").toLowerCase().replace(/[^a-z0-9_-]/g,"").slice(0,24);
      if(!code || rooms.has(code)){send(ws,{type:"error",message:"Room already exists or invalid"});return}
      const room={code,host:ws,hostId:Math.random().toString(36).slice(2,10),clients:new Map()};
      ws.room=code;ws.role="host";ws.clientId=room.hostId;rooms.set(code,room);
      send(ws,{type:"created",clientId:room.hostId,room:code});
      return;
    }
    if(m.type==="join"){
      const code=String(m.room||"").toLowerCase().replace(/[^a-z0-9_-]/g,"").slice(0,24);
      const room=rooms.get(code);
      if(!room || room.host.readyState!==WebSocket.OPEN){send(ws,{type:"error",message:"Room not found"});return}
      if(room.clients.size>=5){send(ws,{type:"error",message:"Room is full (6 players max)"});return}
      const id=Math.random().toString(36).slice(2,10);
      room.clients.set(id,{ws,name:String(m.name||"Player").slice(0,20)});
      ws.room=code;ws.role="client";ws.clientId=id;
      send(ws,{type:"joined",clientId:id,hostId:room.hostId,room:code});
      send(room.host,{type:"peer-join",peerId:id,name:String(m.name||"Player").slice(0,20)});
      return;
    }
    if(m.type==="signal"){
      const room=rooms.get(ws.room); if(!room) return;
      const target=String(m.target||"");
      const payload={type:"signal",from:ws.clientId,payload:m.payload};
      if(ws.role==="host"){
        const client=room.clients.get(target); if(client) send(client.ws,payload);
      } else if(ws.role==="client" && target===room.hostId) send(room.host,payload);
      return;
    }
    if(m.type==="leave"){
      ws.close();return;
    }
  });
  ws.on("close",()=>{
    const room=rooms.get(ws.room); if(!room) return;
    if(ws.role==="host"){
      for(const c of room.clients.values()) send(c.ws,{type:"room-closed",reason:"Host disconnected"});
      rooms.delete(room.code);
    } else if(ws.role==="client"){
      room.clients.delete(ws.clientId);
      send(room.host,{type:"peer-left",peerId:ws.clientId});
    }
  });
});
const heartbeat=setInterval(()=>{
  for(const ws of wss.clients){
    if(ws.isAlive===false){ws.terminate();continue}
    ws.isAlive=false;ws.ping();
  }
},30000);
wss.on("close",()=>clearInterval(heartbeat));
server.listen(PORT,"0.0.0.0",()=>console.log("ARSHony relay listening on "+PORT));
