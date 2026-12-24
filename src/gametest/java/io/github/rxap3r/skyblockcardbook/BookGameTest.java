package io.github.rxap3r.skyblockcardbook;

import java.util.Set;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.rxap3r.skyblockcardbook.book.BookContents;
import io.github.rxap3r.skyblockcardbook.book.BookScreen;
import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardLibrary;
import io.github.rxap3r.skyblockcardbook.cards.CardPage;
import io.github.rxap3r.skyblockcardbook.settings.SettingsScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/** Plays made-up Hypixel messages in the real game, opens the book with its key and takes screenshots. */
public final class BookGameTest implements FabricClientGameTest {
	/** The reveals run in real time, which the test may play faster than ticks. */
	private static final int WAIT = 2000;
	private static final String[] MESSAGES = {
			"§aYou are playing on profile: §eApple",
			"§8Profile ID: 00000000-0000-4000-8000-00000000000a",
			"§5§lVERY RARE DROP!  §r§7(§r§f§r§5Revenant Catalyst§r§7) §r§b(+§r§b208% §r§b✯ Magic Find§r§b)",
			"§6§lRARE DROP! §r§6Scythe Blade §r§b(+§r§b240% §r§b✯ Magic Find§r§b)",
			"§6§lRARE DROP! §r§6Scythe Blade §r§b(+§r§b312% §r§b✯ Magic Find§r§b)",
			"§5§lVERY RARE DROP!  §r§7(§r§f§r§2◆ Pestilence Rune I§r§7) §r§b(+190% ✯ Magic Find)",
			"§d§lCRAZY RARE DROP!  §r§7(§r§f§r§5Beheaded Horror§r§7) §r§b(+190% ✯ Magic Find)",
			"§c§lINSANE DROP!  §r§7(§r§f§r§6Warden Heart§r§7) §r§b(+305% ✯ Magic Find)",
			"§5§lVERY RARE DROP!  §r§7(§r§f§r§6Hazmat Enderman§r§7) §r§b(+190% ✯ Magic Find)"
	};

	private static final Set<String> PAGES_TO_SEE = Set.of("livid", "master_mode", "dungeon_armor", "dragons", "dungeon_books", "fish_family", "odds_and_ends");

	private static final String[] OTHER_MESSAGES = {
			"RARE REWARD! %s found a Shadow Assassin Helmet in their Bedrock Chest!",
			"RARE REWARD! %s found a Shadow Assassin Chestplate in their Bedrock Chest!",
			"RARE REWARD! %s found a Shadow Assassin Boots in their Bedrock Chest!",
			"RARE DROP! Skeleton Master Chestplate (+190%% ✯ Magic Find)",
			"RARE REWARD! %s found a Necron's Handle in their Bedrock Chest!",
			"RARE REWARD! %s found a Hellstorm Wand in their Paid Chest!",
			"§6§lPET DROP! §r§5Squid §r§b(+§r§b168%% §r§b✯ Magic Find§r§b)",
			"  §r§b§l§r§f§lVANGUARD §r§b§lCORPSE LOOT!",
			"    §r§9☠ Fine Onyx Gemstone §r§8x2",
			"    §r§6Shattered Locket",
			"RARE DROP! You dug out a Minos Relic!"
	};

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			context.runOnClient(client -> {
				for (String message : MESSAGES) {
					SkyBlockCardBook.tracker().onServerMessage(message, client.getUser().getName());
				}
			});
			context.getInput().resizeWindow(960, 540);
			context.runOnClient(client -> client.options.guiScale().set(2));
			context.getInput().pressKey(InputConstants.KEY_K);
			context.waitForScreen(BookScreen.class);
			// Player heads arrive from Mojang's servers a moment later.
			context.waitTicks(40);
			context.getInput().setCursorPos(5, 5);
			context.waitTicks(2);
			context.takeScreenshot("book-found");
			moveTo(context, 390, 70);
			// The tilt follows in real time, not in ticks.
			long start = Util.getMillis();
			context.waitFor(client -> Util.getMillis() - start > 1000, WAIT);
			context.takeScreenshot("book-tilt");
			moveTo(context, 50, 150);
			context.waitTicks(2);
			context.takeScreenshot("book-hover");
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			context.getInput().setCursorPos(5, 5);
			context.waitTicks(2);
			context.takeScreenshot("book-clicked");
			context.runOnClient(client -> {
				String selected = ((BookScreen) client.gui.screen()).selected().name();
				if (!selected.equals("Scythe Blade")) {
					throw new AssertionError("Clicked on Scythe Blade, but the book shows " + selected);
				}
			});
			context.getInput().scroll(-1);
			context.getInput().scroll(-1);
			context.waitTicks(40);
			context.takeScreenshot("book-other-page");
			context.getInput().pressKey(InputConstants.KEY_K);
			context.waitFor(client -> client.gui.screen() == null);
			testReveals(context);
			testCommand(context);
			testPickup(context, world);
			testSettings(context);
			testTabs(context);
			testExtras(context);
		}
	}

	/** The cards from above waited while the book was open: first the Holo card, then all others together. */
	private static void testReveals(ClientGameTestContext context) {
		screenshotAt(context, "Warden Heart", 1, 600, "reveal-full-screen-face-down");
		screenshotAt(context, "Warden Heart", 1, 1080, "reveal-full-screen-flip");
		screenshotAt(context, "Warden Heart", 1, 2000, "reveal-full-screen");
		screenshotAt(context, "Warden Heart", 1, 4200, "reveal-full-screen-into-book");
		screenshotAt(context, "Revenant Catalyst", 6, 1000, "reveal-summary");
		context.waitFor(client -> SkyBlockCardBook.reveals().current().isEmpty(), WAIT);

		context.runOnClient(client -> {
			Scoreboard scoreboard = client.level.getScoreboard();
			Objective sidebar = scoreboard.addObjective("test", ObjectiveCriteria.DUMMY, Component.literal("SKYBLOCK"),
					ObjectiveCriteria.RenderType.INTEGER, false, null);
			scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, sidebar);
			PlayerTeam line = scoreboard.addPlayerTeam("line");
			line.setPlayerPrefix(Component.literal("Slay the "));
			line.setPlayerSuffix(Component.literal("boss!"));
			scoreboard.addPlayerToTeam("§a", line);
			scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly("§a"), sidebar).set(1);
		});
		context.waitTicks(20);
		context.runOnClient(client -> SkyBlockCardBook.tracker().onServerMessage(MESSAGES[3],
				client.getUser().getName()));
		context.waitTicks(60);
		context.takeScreenshot("reveal-waits-for-boss");
		context.runOnClient(client -> {
			if (SkyBlockCardBook.reveals().current().isPresent()) {
				throw new AssertionError("A card is shown during a boss fight");
			}
			client.level.getScoreboard().removeObjective(client.level.getScoreboard().getObjective("test"));
		});
		screenshotAt(context, "Scythe Blade", 1, 450, "reveal-popup-face-down");
		screenshotAt(context, "Scythe Blade", 1, 1500, "reveal-popup");
		context.waitFor(client -> SkyBlockCardBook.reveals().current().isEmpty(), WAIT);
	}

	/** Typed like a player would. The chat closes itself afterwards, and the book has to stay open. */
	private static void testCommand(ClientGameTestContext context) {
		context.getInput().pressKey(InputConstants.KEY_T);
		context.waitForScreen(ChatScreen.class);
		context.getInput().typeChars("/" + SkyBlockCardBook.OPEN_BOOK_COMMAND);
		context.getInput().pressKey(InputConstants.KEY_RETURN);
		context.waitForScreen(BookScreen.class);
		context.waitTicks(5);
		context.runOnClient(client -> {
			if (!(client.gui.screen() instanceof BookScreen)) {
				throw new AssertionError("The book closed again after the command");
			}
		});
		context.getInput().pressKey(InputConstants.KEY_K);
		context.waitFor(client -> client.gui.screen() == null);
	}

	/** The item comes from the server, like on Hypixel. The mod only sees that it is new in the inventory. */
	private static void testPickup(ClientGameTestContext context, TestSingleplayerContext world) {
		for (int i = 0; i < 120; i++) {
			context.runOnClient(client -> SkyBlockCardBook.inventory().tick(client));
		}
		world.getServer().runCommand("give @a minecraft:leather_helmet[custom_name=\"Superior Dragon Helmet\","
				+ "custom_data={id:\"SUPERIOR_DRAGON_HELMET\",uuid:\"00000000-0000-4000-8000-0000000000aa\"}]");
		context.waitTicks(20);
		for (int i = 0; i < 8; i++) {
			context.runOnClient(client -> SkyBlockCardBook.inventory().tick(client));
		}
		screenshotAt(context, "Superior Dragon Helmet", 1, 1500, "reveal-picked-up");
		context.waitFor(client -> SkyBlockCardBook.reveals().current().isEmpty(), WAIT);
	}

	/** Waits until a reveal has run for this many milliseconds. */
	private static void screenshotAt(ClientGameTestContext context, String firstCard, int cards, int time,
			String name) {
		context.waitFor(client -> SkyBlockCardBook.reveals().current().filter(reveal -> reveal.cards().size() == cards
				&& reveal.cards().getFirst().card().name().equals(firstCard)).isPresent()
				&& SkyBlockCardBook.reveals().shownFor() >= time, WAIT);
		context.takeScreenshot(name);
	}

	private static void testSettings(ClientGameTestContext context) {
		context.getInput().pressKey(InputConstants.KEY_K);
		context.waitForScreen(BookScreen.class);
		click(context, 420, 16);
		context.waitForScreen(SettingsScreen.class);
		context.getInput().setCursorPos(480, 100);
		context.waitTicks(20);
		context.takeScreenshot("settings");
		// Popup position: from "Left" to "Right".
		context.getInput().setCursorPos(480, 147);
		for (int i = 0; i < 3; i++) {
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			context.waitTicks(1);
		}
		context.runOnClient(client -> client.gui.screen().onClose());
		context.waitForScreen(BookScreen.class);
	}

	/** Opens every page of every tab. The book is still open. */
	private static void testTabs(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String message : OTHER_MESSAGES) {
				SkyBlockCardBook.tracker().onServerMessage(message.formatted(client.getUser().getName()), client.getUser().getName());
			}
		});
		AllCards cards = AllCards.load();
		for (int tab = 0; tab < cards.activities().size(); tab++) {
			CardLibrary activity = cards.activities().get(tab);
			moveTo(context, tab * 33 + 39, 14);
			context.waitTicks(2);
			if (tab == 1) {
				context.takeScreenshot("tab-tooltip");
			}
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			for (CardPage page : activity.pages()) {
				context.waitTicks(1);
				if (page == activity.pages().getFirst()) {
					context.waitTicks(4);
					context.takeScreenshot("tab-" + activity.name());
				} else if (PAGES_TO_SEE.contains(page.id())) {
					context.waitTicks(20);
					context.takeScreenshot("page-" + page.id());
				}
				context.runOnClient(client -> {
					Card selected = ((BookScreen) client.gui.screen()).selected();
					if (!page.cards().contains(selected)) {
						throw new AssertionError(page.name() + " should be open, but the book shows " + selected.id());
					}
				});
				for (int sheet = 0; sheet < page.cards().size(); sheet += BookContents.CARDS_ON_A_SHEET) {
					context.getInput().scroll(-1);
				}
			}
		}
	}

	/** Search, filter, marking, frames and the golden page. The book is still open. */
	private static void testExtras(ClientGameTestContext context) {
		drop(context, "INSANE DROP! (Warden Heart)", 24);
		drop(context, "RARE DROP! (Scythe Blade)", 8);
		drop(context, "RARE DROP! (Revenant Catalyst)", 2);
		click(context, 39, 14);
		context.waitTicks(5);
		context.takeScreenshot("extras-frames");
		click(context, 290, 16);
		context.getInput().typeChars("kuudra");
		context.waitTicks(5);
		context.takeScreenshot("extras-search");
		context.runOnClient(client -> {
			Card selected = ((BookScreen) client.gui.screen()).selected();
			if (!selected.id().startsWith("kuudra/")) {
				throw new AssertionError("Searched for kuudra, but the book shows " + selected.name());
			}
		});
		click(context, 39, 14);
		click(context, 360, 16);
		context.waitTicks(3);
		context.takeScreenshot("extras-missing-only");
		// Every card of the page: marking one takes it out of the list, and the next one moves up.
		for (int i = 0; i < 7; i++) {
			click(context, 50, 90);
			click(context, 350, 218);
			if (i == 0) {
				click(context, 360, 16);
				context.waitTicks(3);
				context.takeScreenshot("extras-marked");
				click(context, 360, 16);
			}
		}
		context.waitTicks(3);
		context.takeScreenshot("extras-nothing-missing");
		click(context, 360, 16);
		context.waitTicks(3);
		context.takeScreenshot("extras-golden-page");
		testSmallWindow(context);
		context.getInput().pressKey(InputConstants.KEY_K);
		context.waitFor(client -> client.gui.screen() == null);
		context.runOnClient(client -> SkyBlockCardBook.reveals().clear());
		drop(context, "RARE DROP! (Scythe Blade)", 1);
		screenshotAt(context, "Scythe Blade", 1, 1500, "extras-popup-right");
	}

	/** The menu is too small for the book here, so it is drawn smaller. Clicks still have to hit. */
	private static void testSmallWindow(ClientGameTestContext context) {
		context.getInput().resizeWindow(1280, 720);
		context.runOnClient(client -> client.options.guiScale().set(3));
		context.waitTicks(3);
		click(context, 100, 150);
		context.waitTicks(3);
		context.takeScreenshot("small-window");
		context.runOnClient(client -> {
			String selected = ((BookScreen) client.gui.screen()).selected().name();
			if (!selected.equals("◆ Snake Rune I")) {
				throw new AssertionError("Clicked on Snake Rune I, but the book shows " + selected);
			}
		});
	}

	private static void drop(ClientGameTestContext context, String message, int times) {
		context.runOnClient(client -> {
			for (int i = 0; i < times; i++) {
				SkyBlockCardBook.tracker().onServerMessage(message, client.getUser().getName());
			}
		});
	}

	/** @param x and y in the area of the book, see BookLayout */
	private static void moveTo(ClientGameTestContext context, int x, int y) {
		context.getInput().setCursorPos(
				context.computeOnClient(client -> ((BookScreen) client.gui.screen()).windowX(x)),
				context.computeOnClient(client -> ((BookScreen) client.gui.screen()).windowY(y)));
	}

	private static void click(ClientGameTestContext context, int x, int y) {
		moveTo(context, x, y);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(1);
	}
}
