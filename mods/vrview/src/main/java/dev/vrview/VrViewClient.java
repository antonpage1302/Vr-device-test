package dev.vrview;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class VrViewClient implements ClientModInitializer {
    private static State last;
    private static long lastSent;

    @Override
    public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("floating_hotbar")) return;
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            last = null;
            if (ClientPlayNetworking.canSend(State.TYPE)) sender.sendPacket(new State("", false));
        });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            ScreenEvents.beforeExtract(screen).register((s, g, mx, my, delta) -> {
                String text = s.getTitle().getString();
                String hover = hovered(s);
                if (!hover.isEmpty()) text += " > " + hover;
                send(new State(text, s instanceof AbstractContainerScreen<?>), false);
            });
            ScreenEvents.remove(screen).register(s -> send(new State("", false), true));
        });
    }

    private static String hovered(ContainerEventHandler parent) {
        for (GuiEventListener child : parent.children()) {
            if (child instanceof AbstractWidget w && w.isHovered()) return w.getMessage().getString();
            if (child instanceof ContainerEventHandler c) {
                String found = hovered(c);
                if (!found.isEmpty()) return found;
            }
        }
        return "";
    }

    private static void send(State state, boolean now) {
        if (state.equals(last) || (!now && System.currentTimeMillis() - lastSent < 250)) return;
        if (!ClientPlayNetworking.canSend(State.TYPE)) return;
        ClientPlayNetworking.send(state);
        last = state;
        lastSent = System.currentTimeMillis();
    }
}
