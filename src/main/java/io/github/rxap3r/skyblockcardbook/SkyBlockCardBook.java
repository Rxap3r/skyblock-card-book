package io.github.rxap3r.skyblockcardbook;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.rxap3r.skyblockcardbook.book.BookScreen;
import io.github.rxap3r.skyblockcardbook.cards.CardLibrary;
import io.github.rxap3r.skyblockcardbook.collection.CollectionStore;
import io.github.rxap3r.skyblockcardbook.collection.DropTracker;
import java.time.Clock;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Starting point of the mod. Fabric calls it once while the game starts. */
public final class SkyBlockCardBook implements ClientModInitializer {
	/** Stable for ever: resources, settings and saved data depend on it. */
	public static final String MOD_ID = "skyblock-card-book";
	/** Stable for ever: the player's own key setting depends on it. */
	public static final String OPEN_BOOK_KEY = "key.skyblock-card-book.open_book";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static DropTracker tracker;

	@Override
	public void onInitializeClient() {
		CardLibrary library = CardLibrary.load("slayer");
		CollectionStore store = new CollectionStore(
				FabricLoader.getInstance().getConfigDir().resolve(MOD_ID).resolve("collections"),
				SkyBlockCardBook::warnPlayer);
		tracker = new DropTracker(library, store, Clock.systemUTC());

		// Another mod may hide a drop message, but the drop still counts.
		ClientReceiveMessageEvents.GAME.register(SkyBlockCardBook::onServerMessage);
		ClientReceiveMessageEvents.GAME_CANCELED.register(SkyBlockCardBook::onServerMessage);
		ClientPlayConnectionEvents.DISCONNECT.register((connection, client) -> client.execute(tracker::onDisconnect));

		KeyMapping openBook = KeyMappingHelper.registerKeyMapping(new KeyMapping(OPEN_BOOK_KEY, InputConstants.KEY_K,
				KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"))));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openBook.consumeClick()) {
				client.gui.setScreen(new BookScreen(library, tracker.currentCollection(), openBook));
			}
		});
		LOGGER.info("SkyBlock Card Book loaded");
	}

	/** For the test in the real game, which can't join Hypixel. */
	static DropTracker tracker() {
		return tracker;
	}

	private static void onServerMessage(Component message, boolean actionBar) {
		Minecraft client = Minecraft.getInstance();
		if (!actionBar && isHypixel(client.getCurrentServer())) {
			tracker.onServerMessage(message.getString(), client.getUser().getName());
		}
	}

	private static boolean isHypixel(ServerData server) {
		return server != null && server.ip.toLowerCase(Locale.ROOT).matches("(.+\\.)?hypixel\\.net\\.?(:\\d+)?");
	}

	/** Waits for the next tick, because a warning can come up before the chat exists. */
	private static void warnPlayer(String text) {
		Minecraft client = Minecraft.getInstance();
		client.execute(() -> client.gui.hud.getChat().addClientSystemMessage(
				Component.literal("[SkyBlock Card Book] " + text).withStyle(ChatFormatting.RED)));
	}
}
