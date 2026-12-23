package io.github.rxap3r.skyblockcardbook.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsStoreTest {
	@TempDir
	Path folder;
	private final List<String> warnings = new ArrayList<>();

	private Path file() {
		return folder.resolve("mod").resolve("settings.json");
	}

	private SettingsStore open() {
		return new SettingsStore(file(), warnings::add);
	}

	private SettingsStore openWith(String text) throws IOException {
		Files.createDirectories(file().getParent());
		Files.writeString(file(), text);
		return open();
	}

	/** Never change these names: they are in every player's settings file. */
	@Test
	void namesInTheFileStayTheSame() throws IOException {
		SettingsStore store = open();
		for (var size : List.of("by_tier", "side_popup", "full_screen", "off")) {
			store.set(new Settings(RevealSize.valueOf(size.toUpperCase(java.util.Locale.ROOT)), true, false, RevealPosition.LEFT, 100));
			assertEquals(JsonParser.parseString("{\"version\": 3, \"reveal_size\": \"" + size
					+ "\", \"off_during_boss_fights\": true, \"reveal_sounds\": false, \"reveal_position\": \"left\", \"reveal_volume\": 100}"), JsonParser.parseString(Files.readString(file())));
		}
	}

	@Test
	void defaultsAreWrittenOnTheFirstStart() {
		assertEquals(new Settings(RevealSize.BY_TIER, true, true, RevealPosition.LEFT, 100), open().get());
		assertTrue(Files.exists(file()));
	}

	@Test
	void changesAreKept() {
		SettingsStore store = open();
		store.set(store.get().withRevealSize(RevealSize.SIDE_POPUP).withOffDuringBossFights(false).withRevealSounds(false));
		assertEquals(new Settings(RevealSize.SIDE_POPUP, false, false, RevealPosition.LEFT, 100), open().get());
	}

	@Test
	void missingAndUnknownValuesGetTheDefault() throws IOException {
		assertEquals(new Settings(RevealSize.BY_TIER, false, true, RevealPosition.LEFT, 100),
				openWith("{\"version\": 1, \"reveal_size\": \"huge\", \"off_during_boss_fights\": false}").get());
		assertEquals(Settings.DEFAULTS, openWith("{\"version\": 1}").get());
		assertEquals(List.of(), warnings);
	}

	@Test
	void damagedFileIsPutAside() throws IOException {
		SettingsStore store = openWith("{\"version\": 1, \"rev");
		assertEquals(Settings.DEFAULTS, store.get());
		assertEquals(1, warnings.size());
		try (var files = Files.list(file().getParent())) {
			assertTrue(files.anyMatch(file -> file.getFileName().toString().startsWith("settings.damaged-")));
		}
		store.set(store.get().withRevealSize(RevealSize.OFF));
		assertEquals(RevealSize.OFF, open().get().revealSize());
	}

	@Test
	void fileFromANewerVersionIsNotTouched() throws IOException {
		String newer = "{\"version\": 99}";
		SettingsStore store = openWith(newer);
		store.set(store.get().withRevealSize(RevealSize.OFF));
		assertEquals(newer, Files.readString(file()));
		assertEquals(1, warnings.size());
	}

	@Test
	void versionOneGetsSoundsAndKeepsTheRest() throws IOException {
		assertEquals(new Settings(RevealSize.OFF, false, true, RevealPosition.LEFT, 100),
				openWith("{\"version\": 1, \"reveal_size\": \"off\", \"off_during_boss_fights\": false}").get());
	}

	@Test
	void namesOfThePositionsStayTheSame() throws IOException {
		SettingsStore store = open();
		for (var position : List.of("top_left", "left", "bottom_left", "top_right", "right", "bottom_right")) {
			store.set(store.get().withRevealPosition(RevealPosition.valueOf(position.toUpperCase(java.util.Locale.ROOT))));
			assertEquals(position, JsonParser.parseString(Files.readString(file())).getAsJsonObject()
					.get("reveal_position").getAsString());
		}
	}

	@Test
	void versionTwoKeepsThePopupWhereItWas() throws IOException {
		assertEquals(new Settings(RevealSize.OFF, false, false, RevealPosition.LEFT, 100),
				openWith("{\"version\": 2, \"reveal_size\": \"off\", \"off_during_boss_fights\": false,"
						+ " \"reveal_sounds\": false}").get());
	}

	@Test
	void volumeStaysBetween0And100() throws IOException {
		assertEquals(100, openWith("{\"version\": 3, \"reveal_volume\": 900}").get().revealVolume());
		assertEquals(0, openWith("{\"version\": 3, \"reveal_volume\": -5}").get().revealVolume());
	}
}
