package io.github.rxap3r.skyblockcardbook;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.rxap3r.skyblockcardbook.book.BookScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Plays made-up Hypixel messages in the real game, opens the book with its key and takes screenshots. */
public final class BookGameTest implements FabricClientGameTest {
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

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			context.runOnClient(client -> {
				for (String message : MESSAGES) {
					SkyBlockCardBook.tracker().onServerMessage(message, client.getUser().getName());
				}
			});
			context.getInput().resizeWindow(1280, 720);
			context.runOnClient(client -> client.options.guiScale().set(3));
			context.getInput().pressKey(InputConstants.KEY_K);
			context.waitForScreen(BookScreen.class);
			// Player heads arrive from Mojang's servers a moment later.
			context.waitTicks(40);
			context.getInput().setCursorPos(5, 5);
			context.waitTicks(2);
			context.takeScreenshot("book-found");
			context.getInput().setCursorPos(560, 260);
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
		}
	}
}
