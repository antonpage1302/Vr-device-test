package dev.vrview;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class VrView implements ModInitializer {
    private static final Map<UUID, State> STATES = new HashMap<>();
    private int ticks;

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(State.TYPE, State.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(State.TYPE, (payload, context) ->
            STATES.put(context.player().getUUID(), payload));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.player.getUUID();
            STATES.remove(id);
            run(server, "kill @e[tag=" + tag(id) + "]");
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            boolean refresh = ++ticks % 5 == 0;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                UUID id = p.getUUID();
                State state = STATES.get(id);
                if (state == null) continue;
                if (refresh) update(server, id, state);
                run(server, "execute at " + id + " rotated ~ 0 run tp @e[tag=" + tag(id) + "] ^ ^ ^1.2 ~ ~");
            }
        });
    }

    private static void update(MinecraftServer server, UUID id, State state) {
        for (int i = 0; i < 9; i++) slot(server, id, "h" + i, "hotbar." + i, (4 - i) * 0.18, 1.35);
        for (int i = 0; i < 27; i++) {
            if (state.inventory()) {
                slot(server, id, "i" + i, "inventory." + i, (4 - i % 9) * 0.18, 1.95 - (i / 9) * 0.18);
            } else {
                run(server, "kill @e[tag=" + tag(id) + "_i" + i + "]");
            }
        }
        String label = tag(id) + "_text";
        spawn(server, id, label, "text_display", "billboard:\"center\",text:\"\"," + transform(0, 2.2, 0.4));
        String text = state.text().replaceAll("[\"\\\\\\p{Cntrl}]", "");
        if (text.length() > 60) text = text.substring(0, 60);
        run(server, "data merge entity @e[tag=" + label + ",limit=1] {text:\"" + text + "\"}");
    }

    private static void slot(MinecraftServer server, UUID id, String name, String slot, double x, double y) {
        String t = tag(id) + "_" + name;
        spawn(server, id, t, "item_display", "item_display:\"gui\"," + transform(x, y, 0.16));
        run(server, "item replace entity @e[tag=" + t + ",limit=1] contents from entity " + id + " " + slot);
    }

    private static void spawn(MinecraftServer server, UUID id, String unique, String type, String nbt) {
        run(server, "execute unless entity @e[tag=" + unique + "] at " + id + " run summon " + type
            + " ~ ~ ~ {Tags:[\"" + tag(id) + "\",\"" + unique + "\"],teleport_duration:2," + nbt + "}");
    }

    private static String transform(double x, double y, double s) {
        return String.format(Locale.ROOT, "transformation:{translation:[%.2ff,%.2ff,0f],scale:[%.2ff,%.2ff,%.2ff],"
            + "left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}", x, y, s, s, s);
    }

    private static String tag(UUID id) {
        return "vrv_" + id.toString().replace("-", "");
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(
            server.createCommandSourceStack().withSuppressedOutput(), command);
    }
}
