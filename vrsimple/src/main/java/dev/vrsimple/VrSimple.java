package dev.vrsimple;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;

public class VrSimple implements ModInitializer {
    private static final Set<UUID> VR = new HashSet<>();
    private int ticks;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            // /vr - включить или выключить контроллеры для себя
            dispatcher.register(Commands.literal("vr").executes(ctx -> {
                ServerPlayer p = ctx.getSource().getPlayerOrException();
                if (!VR.add(p.getUUID())) {
                    VR.remove(p.getUUID());
                    run(ctx.getSource().getServer(), "kill @e[tag=" + tag(p.getUUID()) + "]");
                }
                return 1;
            }));
            // /vrmap - построить мультяшную поляну вокруг себя (только для оператора)
            dispatcher.register(Commands.literal("vrmap")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    VillageMap.build(ctx.getSource().getServer(), p.getUUID(), p.blockPosition());
                    return 1;
                }));
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ticks++;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                UUID id = p.getUUID();
                if (!VR.contains(id)) continue;
                hand(server, id, "r", -0.4, "weapon.mainhand");
                hand(server, id, "l", 0.4, "weapon.offhand");
                if (ticks % 20 == 0) weakenMobs(p);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.player.getUUID();
            if (VR.remove(id)) run(server, "kill @e[tag=" + tag(id) + "]");
        });
    }

    // монстры рядом с VR-игроком медленнее и слабее; ближние подсвечиваются
    private static void weakenMobs(ServerPlayer p) {
        for (Monster mob : p.level().getEntitiesOfClass(Monster.class, p.getBoundingBox().inflate(16))) {
            mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
            mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0));
            if (mob.distanceToSqr(p) < 100) mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0));
        }
    }

    private static void hand(MinecraftServer server, UUID id, String side, double x, String slot) {
        String all = tag(id), t = all + "_" + side;
        spawn(server, id, all, t, t + "_body", "block_display", "block_state:{Name:\"minecraft:black_concrete\"},"
            + transform(-0.06, -0.15, -0.06, 0.12, 0.26, 0.12));
        spawn(server, id, all, t, t + "_stick", "block_display", "block_state:{Name:\"minecraft:gray_concrete\"},"
            + transform(-0.025, 0.11, -0.025, 0.05, 0.06, 0.05));
        spawn(server, id, all, t, t + "_item", "item_display", "item_display:\"thirdperson_righthand\","
            + transform(0, 0.15, 0.08, 0.7, 0.7, 0.7));
        if (slot != null) {
            run(server, "item replace entity @e[tag=" + t + "_item,limit=1] contents from entity " + id + " " + slot);
        }
        run(server, String.format(Locale.ROOT,
            "execute at %s rotated ~ 0 run tp @e[tag=%s] ^%.2f ^1.1 ^0.55 ~ ~", id, t, x));
    }

    private static void spawn(MinecraftServer server, UUID id, String all, String hand, String unique,
                              String type, String nbt) {
        run(server, "execute unless entity @e[tag=" + unique + "] at " + id + " run summon " + type
            + " ~ ~1 ~ {Tags:[\"" + all + "\",\"" + hand + "\",\"" + unique + "\"],teleport_duration:2," + nbt + "}");
    }

    private static String transform(double x, double y, double z, double sx, double sy, double sz) {
        return String.format(Locale.ROOT, "transformation:{translation:[%.3ff,%.3ff,%.3ff],scale:[%.3ff,%.3ff,%.3ff],"
            + "left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}", x, y, z, sx, sy, sz);
    }

    private static String tag(UUID id) {
        return "vrs_" + id.toString().replace("-", "");
    }

    static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(
            server.createCommandSourceStack().withSuppressedOutput(), command);
    }
}
