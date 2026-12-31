package dev.cursorshow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class CursorShow implements ClientModInitializer {
    private static final int[] ARROW = {1, 2, 3, 4, 5, 6, 7, 8, 5, 4};

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
            ScreenEvents.afterExtract(screen).register((s, g, mx, my, delta) -> {
                if (client.mouseHandler.isLeftPressed()) {
                    g.fill(mx - 5, my - 5, mx + 6, my + 6, 0x8855FFFF);
                }
                draw(g, mx, my);
            }));
    }

    private static void draw(GuiGraphicsExtractor g, int x, int y) {
        for (int row = 0; row < ARROW.length; row++) {
            g.fill(x - 1, y + row - 1, x + ARROW[row] + 1, y + row + 2, 0xFF000000);
        }
        for (int row = 0; row < ARROW.length; row++) {
            g.fill(x, y + row, x + ARROW[row], y + row + 1, 0xFFFFFFFF);
        }
    }
}
