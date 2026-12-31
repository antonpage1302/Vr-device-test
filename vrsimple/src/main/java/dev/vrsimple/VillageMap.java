package dev.vrsimple;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

/** Своя мультяшная поляна: круглые цветные домики, пруд, тропинки и деревья. */
final class VillageMap {
    static void build(MinecraftServer s, UUID id, BlockPos c) {
        fill(s, id, c, -24, -2, -24, 24, -2, 24, "dirt");
        fill(s, id, c, -24, -1, -24, 24, -1, 24, "grass_block");
        fill(s, id, c, -24, 0, -24, 24, 11, 24, "air");
        fill(s, id, c, -1, -1, -18, 1, -1, 18, "dirt_path");
        fill(s, id, c, -18, -1, -1, 18, -1, 1, "dirt_path");

        dome(s, id, c, -12, -12, "pink_concrete");
        dome(s, id, c, 12, -12, "light_blue_concrete");
        dome(s, id, c, -12, 12, "yellow_concrete");
        dome(s, id, c, 12, 12, "lime_concrete");

        // пруд
        for (int x = -4; x <= 4; x++)
            for (int z = -4; z <= 4; z++)
                if (x * x + z * z <= 18) fill(s, id, c, x, -1, 18 + z, x, -1, 18 + z, "water");

        // деревья с круглыми кронами
        for (int[] t : new int[][] {{-20, 0}, {20, 0}, {0, -20}, {-7, -20}, {19, -19}, {-19, 19}}) {
            fill(s, id, c, t[0], 0, t[1], t[0], 3, t[1], "oak_log");
            for (int x = -2; x <= 2; x++)
                for (int y = -2; y <= 2; y++)
                    for (int z = -2; z <= 2; z++)
                        if (x * x + y * y + z * z <= 5 && !(x == 0 && z == 0 && y <= -1))
                            fill(s, id, c, t[0] + x, 5 + y, t[1] + z, t[0] + x, 5 + y, t[1] + z,
                                "oak_leaves[persistent=true]");
        }
        for (int i = 3; i <= 9; i += 2) {
            fill(s, id, c, i, 0, 3, i, 0, 3, "poppy");
            fill(s, id, c, -i, 0, -3, -i, 0, -3, "dandelion");
        }
    }

    private static void dome(MinecraftServer s, UUID id, BlockPos c, int cx, int cz, String block) {
        for (int x = -5; x <= 5; x++)
            for (int y = 0; y <= 5; y++)
                for (int z = -5; z <= 5; z++) {
                    double d = Math.sqrt(x * x + y * y + z * z);
                    if (d > 4.3 && d <= 5.3) fill(s, id, c, cx + x, y, cz + z, cx + x, y, cz + z, block);
                }
        int door = cz < 0 ? 1 : -1; // дверь смотрит в центр
        fill(s, id, c, cx - 1, 0, cz + 4 * door, cx + 1, 2, cz + 5 * door, "air");
        fill(s, id, c, cx, 0, cz, cx, 0, cz, "lantern");
    }

    private static void fill(MinecraftServer s, UUID id, BlockPos c, int x1, int y1, int z1,
                             int x2, int y2, int z2, String block) {
        VrSimple.run(s, "execute at " + id + " run fill " + (c.getX() + x1) + " " + (c.getY() + y1) + " "
            + (c.getZ() + z1) + " " + (c.getX() + x2) + " " + (c.getY() + y2) + " " + (c.getZ() + z2)
            + " minecraft:" + block);
    }
}
