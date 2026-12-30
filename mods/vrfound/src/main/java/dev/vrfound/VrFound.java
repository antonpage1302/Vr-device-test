package dev.vrfound;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class VrFound implements ModInitializer {
    private static final Set<UUID> VR = new HashSet<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(Net.Hello.TYPE, Net.Hello.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Net.VrList.TYPE, Net.VrList.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Net.Hello.TYPE, (payload, context) -> {
            if (payload.vr()) VR.add(context.player().getUUID());
            broadcast(context.server());
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.player.getUUID();
            if (VR.remove(id)) {
                run(server, "kill @e[type=text_display,tag=" + tag(id) + "]");
                broadcast(server);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                UUID id = p.getUUID();
                if (!VR.contains(id)) continue;
                String t = tag(id);
                run(server, "execute unless entity @e[type=text_display,tag=" + t + "] at " + id
                    + " run summon text_display ~ ~2.55 ~ {Tags:[\"" + t + "\"],billboard:\"center\","
                    + "teleport_duration:2,text:\"Vr (Xr Ar)\"}");
                run(server, "execute at " + id + " run tp @e[type=text_display,tag=" + t + "] ~ ~2.55 ~");
            }
        });
    }

    private static String tag(UUID id) {
        return "vrf_" + id.toString().replace("-", "");
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(
            server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private static void broadcast(MinecraftServer server) {
        Net.VrList list = new Net.VrList(List.copyOf(VR));
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (ServerPlayNetworking.canSend(p, Net.VrList.TYPE)) ServerPlayNetworking.send(p, list);
        }
    }
}
