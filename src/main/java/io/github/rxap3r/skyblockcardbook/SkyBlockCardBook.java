package io.github.rxap3r.skyblockcardbook;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.rxap3r.skyblockcardbook.book.BookScreen;
import io.github.rxap3r.skyblockcardbook.book.ItemShapes;
import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.collection.CollectionStore;
import io.github.rxap3r.skyblockcardbook.collection.DropTracker;
import io.github.rxap3r.skyblockcardbook.pickup.InventoryWatcher;
import io.github.rxap3r.skyblockcardbook.reveal.RevealOverlay;
import io.github.rxap3r.skyblockcardbook.settings.SettingsStore;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.Queue;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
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

	/** Stable for ever, like the key. Typed as /cardbook, and never sent to the server. */
	public static final String OPEN_BOOK_COMMAND = "cardbook";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** A warning can come up before there is a chat to show it in. */
	private static final Queue<String> WARNINGS = new ArrayDeque<>();

	private static DropTracker tracker;
	private static RevealOverlay reveals;
	private static InventoryWatcher inventory;
	private static boolean openRequested;

	@Override
	public void onInitializeClient() {
		ItemShapes.register();
		AllCards cards = AllCards.load();
		Path folder = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID);
		CollectionStore store = new CollectionStore(folder.resolve("collections"), WARNINGS::add);
		SettingsStore settings = new SettingsStore(folder.resolve("settings.json"), WARNINGS::add);
		reveals = new RevealOverlay(settings::get);
		tracker = new DropTracker(cards, store, Clock.systemUTC(), reveals::add);
		inventory = new InventoryWatcher(tracker::onPickup);
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "reveal"), reveals);

		// Another mod may hide a drop message, but the drop still counts.
		ClientReceiveMessageEvents.GAME.register(SkyBlockCardBook::onServerMessage);
		ClientReceiveMessageEvents.GAME_CANCELED.register(SkyBlockCardBook::onServerMessage);
		ClientPlayConnectionEvents.DISCONNECT.register((connection, client) -> client.execute(() -> {
			tracker.onDisconnect();
			reveals.clear();
		}));

		KeyMapping openBook = KeyMappingHelper.registerKeyMapping(new KeyMapping(OPEN_BOOK_KEY, InputConstants.KEY_K,
				KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"))));
		// The chat closes after the command has run, which would close the book too. So it opens a moment later.
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher
				.register(ClientCommands.literal(OPEN_BOOK_COMMAND).executes(command -> {
					openRequested = true;
					return 1;
				})));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			showWarnings(client);
			if (isHypixel(client.getCurrentServer())) {
				inventory.tick(client);
			}
			boolean open = openRequested;
			openRequested = false;
			while (openBook.consumeClick()) {
				open = true;
			}
			if (open) {
				client.gui.setScreen(new BookScreen(cards, store, tracker.currentCollection(), openBook,
						settings));
			}
		});
		LOGGER.info("SkyBlock Card Book loaded");
	}

	/** For the test in the real game, which can't join Hypixel. */
	static DropTracker tracker() {
		return tracker;
	}

	/** For the test in the real game. */
	static InventoryWatcher inventory() {
		return inventory;
	}

	/** For the test in the real game. */
	static RevealOverlay reveals() {
		return reveals;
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

	private static void showWarnings(Minecraft client) {
		while (client.player != null && !WARNINGS.isEmpty()) {
			client.gui.hud.getChat().addClientSystemMessage(Component
					.literal("[SkyBlock Card Book] " + WARNINGS.remove()).withStyle(ChatFormatting.RED));
		}
	}
}
