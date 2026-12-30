package dev.vrcontrollers;

import dev.vrfound.VrFound;
import java.util.Locale;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class Controllers implements ModInitializer {
    private static final String[][] PARTS = {
        {"black_concrete", "-0.05", "-0.12", "-0.05", "0.10", "0.22", "0.10"},
        {"gray_concrete", "-0.08", "0.10", "-0.07", "0.16", "0.07", "0.18"},
        {"light_gray_concrete", "-0.05", "0.17", "0.00", "0.04", "0.05", "0.04"},
        {"light_blue_concrete", "0.02", "0.17", "0.05", "0.03", "0.02", "0.03"}
    };

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                UUID id = p.getUUID();
                if (!VrFound.VR.contains(id)) continue;
                hand(server, id, "l", 0.4);
                hand(server, id, "r", -0.4);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.player.getUUID();
            run(server, "kill @e[type=block_display,tag=" + tag(id, "l") + "]");
            run(server, "kill @e[type=block_display,tag=" + tag(id, "r") + "]");
        });
    }

    private static void hand(MinecraftServer server, UUID id, String side, double x) {
        String tag = tag(id, side);
        for (int i = 0; i < PARTS.length; i++) {
            String[] s = PARTS[i];
            run(server, "execute unless entity @e[type=block_display,tag=" + tag + "_" + i + "] at " + id
                + " run summon block_display ~ ~1.1 ~ {Tags:[\"" + tag + "\",\"" + tag + "_" + i + "\"],"
                + "teleport_duration:2,block_state:{Name:\"minecraft:" + s[0] + "\"},"
                + "transformation:{translation:[" + s[1] + "f," + s[2] + "f," + s[3] + "f],"
                + "scale:[" + s[4] + "f," + s[5] + "f," + s[6] + "f],"
                + "left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}");
        }
        run(server, String.format(Locale.ROOT,
            "execute at %s rotated ~ 0 run tp @e[type=block_display,tag=%s] ^%.2f ^1.1 ^0.55 ~ ~", id, tag, x));
    }

    private static String tag(UUID id, String side) {
        return "vrc" + side + "_" + id.toString().replace("-", "");
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(
            server.createCommandSourceStack().withSuppressedOutput(), command);
    }
}
