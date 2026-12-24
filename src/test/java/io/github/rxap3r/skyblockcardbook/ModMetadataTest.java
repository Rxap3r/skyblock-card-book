package io.github.rxap3r.skyblockcardbook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import net.fabricmc.api.ClientModInitializer;
import org.junit.jupiter.api.Test;

class ModMetadataTest {
	/** Never change this value: users' settings and collections depend on it. */
	@Test
	void modIdStaysTheSame() throws IOException {
		assertEquals("skyblock-card-book", SkyBlockCardBook.MOD_ID);
		assertEquals(SkyBlockCardBook.MOD_ID, metadata().get("id").getAsString());
	}

	/** Never change this value either: it holds the key the player chose. */
	@Test
	void keySettingStaysTheSame() throws IOException {
		assertEquals("key.skyblock-card-book.open_book", SkyBlockCardBook.OPEN_BOOK_KEY);
		assertTrue(json("/assets/skyblock-card-book/lang/en_us.json").has(SkyBlockCardBook.OPEN_BOOK_KEY));
	}

	/** Never change this value: players know the command and may have put it on a key. */
	@Test
	void commandStaysTheSame() {
		assertEquals("cardbook", SkyBlockCardBook.OPEN_BOOK_COMMAND);
	}

	@Test
	void entrypointIsAClientMod() throws Exception {
		String name = metadata().getAsJsonObject("entrypoints").getAsJsonArray("client").get(0).getAsString();
		assertTrue(ClientModInitializer.class.isAssignableFrom(Class.forName(name)));
	}

	@Test
	void modIsClientOnlyAndVersionsAreFilledIn() throws IOException {
		assertEquals("client", metadata().get("environment").getAsString());
		assertFalse(metadata().toString().contains("${"));
	}

	private static JsonObject metadata() throws IOException {
		return json("/fabric.mod.json");
	}

	private static JsonObject json(String path) throws IOException {
		try (var in = ModMetadataTest.class.getResourceAsStream(path)) {
			assertNotNull(in, path + " is missing");
			try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
				return JsonParser.parseReader(reader).getAsJsonObject();
			}
		}
	}
}
