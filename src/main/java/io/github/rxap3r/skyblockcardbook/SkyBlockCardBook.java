package io.github.rxap3r.skyblockcardbook;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Starting point of the mod. Fabric calls it once while the game starts. */
public final class SkyBlockCardBook implements ClientModInitializer {
	/** Stable for ever: resources, settings and saved data depend on it. */
	public static final String MOD_ID = "skyblock-card-book";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOGGER.info("SkyBlock Card Book loaded");
	}
}
