package dev.adv3d;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;

public class Adv3D implements ModInitializer {
    private static final class Popup {
        final String text;
        int age;
        Popup(String text) { this.text = text; }
    }

    private static final Map<UUID, Popup> POPUPS = new HashMap<>();

    public static void show(UUID player, String title) {
        String clean = title.replaceAll("[\"\\\\\\p{Cntrl}]", "");
        POPUPS.put(player, new Popup("★ " + clean + " ★"));
    }

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> POPUPS.entrySet().removeIf(entry -> {
            UUID id = entry.getKey();
            Popup p = entry.getValue();
            String tag = tag(id);
            if (p.age == 0) {
                run(server, "kill @e[tag=" + tag + "]");
                run(server, "execute at " + id + " run summon text_display ~ ~2 ~ {Tags:[\"" + tag + "\"],"
                    + "billboard:\"center\",teleport_duration:2,text:\"" + p.text + "\"}");
            }
            // первые полсекунды подлетает издалека (4 блока) к 2 блокам
            double distance = 4.0 - 2.0 * Math.min(1.0, p.age / 10.0);
            run(server, String.format(Locale.ROOT,
                "execute as %s at @s anchored eyes run tp @e[tag=%s] ^ ^0.45 ^%.2f", id, tag, distance));
            if (++p.age < 100) return false;
            run(server, "kill @e[tag=" + tag + "]");
            return true;
        }));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.player.getUUID();
            if (POPUPS.remove(id) != null) run(server, "kill @e[tag=" + tag(id) + "]");
        });
    }

    private static String tag(UUID id) {
        return "adv_" + id.toString().replace("-", "");
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(
            server.createCommandSourceStack().withSuppressedOutput(), command);
    }
}
