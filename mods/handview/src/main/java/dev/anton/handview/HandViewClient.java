package dev.anton.handview;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HandViewClient implements ClientModInitializer {
    public static final String MOD_ID = "handview";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("HandView initialized for Minecraft 26.3. Items use the normal first-person render path for stereo compatibility.");
    }
}
