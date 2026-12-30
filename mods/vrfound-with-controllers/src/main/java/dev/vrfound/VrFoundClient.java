package dev.vrfound;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

public class VrFoundClient implements ClientModInitializer {
    public static final Set<UUID> VR = new HashSet<>();

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Net.VrList.TYPE, (payload, context) -> {
            VR.clear();
            VR.addAll(payload.players());
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (ClientPlayNetworking.canSend(Net.Hello.TYPE)) {
                sender.sendPacket(new Net.Hello(FabricLoader.getInstance().isModLoaded("floating_hotbar")));
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> VR.clear());
    }
}
