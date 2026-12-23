package io.github.rxap3r.skyblockcardbook.collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CollectionStoreTest {
	private static final Drop HEART = new Drop("2026-01-31T18:00:00Z", "Warden Heart", 1,
			"revenant_horror/warden_heart", "INSANE DROP", 208.0);
	private static final Drop OTHER = new Drop("2026-02-01T18:00:00Z", "Something New", 2, null, "RARE DROP", null);

	@TempDir
	Path folder;
	private final List<String> warnings = new ArrayList<>();

	/** A new store reads everything from disk, like after a restart of the game. */
	private CollectionStore restarted() {
		return new CollectionStore(folder, warnings::add);
	}

	@Test
	void everythingIsStillThereAfterARestart() {
		CollectionStore store = restarted();
		store.add("a", HEART);
		store.rename("a", "Apple");
		store.add("a", OTHER);
		store.add("b", OTHER);
		assertEquals(List.of(HEART, OTHER), restarted().get("a").drops());
		assertEquals("Apple", restarted().get("a").profileName());
		assertEquals(List.of(OTHER), restarted().get("b").drops());
		assertTrue(warnings.isEmpty());
	}

	/** The exact file of format 1. It must stay readable for ever. */
	@Test
	void readsFormatVersion1() throws IOException {
		Files.writeString(folder.resolve("a.json"), """
				{"version":1,"profileId":"a","profileName":"Apple","drops":[{"time":"2026-01-31T18:00:00Z",
				"item":"Warden Heart","amount":1,"card":"revenant_horror/warden_heart","label":"INSANE DROP",
				"magicFind":208.0},{"time":"2026-02-01T18:00:00Z","item":"Something New","amount":2,
				"label":"RARE DROP"}]}""");
		assertEquals(List.of(HEART, OTHER), restarted().get("a").drops());
	}

	@Test
	void damagedFileIsRestoredFromTheBackup() throws IOException {
		restarted().add("a", HEART);
		restarted().get("a"); // opening it makes today's backup
		Files.writeString(folder.resolve("a.json"), "{\"version\":1,\"dro");
		assertEquals(List.of(HEART), restarted().get("a").drops());
		assertEquals(1, warnings.size());
		assertEquals(List.of(HEART), restarted().get("a").drops());
		assertEquals(1, warnings.size(), "the restored collection has to be saved");
		try (Stream<Path> files = Files.list(folder)) {
			assertTrue(files.anyMatch(file -> file.getFileName().toString().startsWith("a.damaged-")));
		}
	}

	@Test
	void fileFromANewerVersionIsNotTouched() throws IOException {
		String newer = "{\"version\":999,\"something\":\"new\"}";
		Files.writeString(folder.resolve("a.json"), newer);
		restarted().add("a", HEART);
		assertEquals(newer, Files.readString(folder.resolve("a.json")));
		assertEquals(1, warnings.size());
	}

	@Test
	void onlyTheLastBackupsAreKept() throws IOException {
		restarted().add("a", HEART);
		Files.createDirectories(folder.resolve("backups"));
		for (int day = 10; day < 25; day++) {
			Files.writeString(folder.resolve("backups/a_2020-01-" + day + ".json"), "{}");
		}
		restarted().get("a");
		try (Stream<Path> files = Files.list(folder.resolve("backups"))) {
			assertEquals(CollectionStore.BACKUPS_KEPT, files.count());
		}
		assertFalse(Files.exists(folder.resolve("backups/a_2020-01-10.json")));
	}

	/** The exact file of format 2. It must stay readable for ever. */
	@Test
	void readsFormatVersion2() throws IOException {
		Files.writeString(folder.resolve("a.json"), """
				{"version":2,"profileId":"a","profileName":"Apple","drops":[],
				"markedCards":[{"card":"revenant_horror/warden_heart","time":"2026-01-31T18:00:00Z"}],
				"unseenCards":["revenant_horror/beheaded_horror"]}""");
		ProfileCollection collection = restarted().get("a");
		assertEquals(List.of(new MarkedCard("revenant_horror/warden_heart", "2026-01-31T18:00:00Z")),
				collection.marked());
		assertEquals(List.of("revenant_horror/beheaded_horror"), collection.unseen());
		assertTrue(warnings.isEmpty());
	}

	@Test
	void cardsFromFormat1DontStartToGlow() throws IOException {
		Files.writeString(folder.resolve("a.json"), """
				{"version":1,"profileId":"a","profileName":"Apple","drops":[{"time":"2026-01-31T18:00:00Z",
				"item":"Warden Heart","amount":1,"card":"revenant_horror/warden_heart","label":"INSANE DROP"}]}""");
		CollectionStore store = restarted();
		assertTrue(store.get("a").has(HEART.card()));
		assertFalse(store.get("a").isUnseen(HEART.card()));
		store.add("a", HEART);
		assertEquals(2, restarted().get("a").timesFound(HEART.card()));
	}

	@Test
	void newCardGlowsUntilItWasSeen() {
		CollectionStore store = restarted();
		store.add("a", HEART);
		assertTrue(restarted().get("a").isUnseen(HEART.card()));
		store.see("a", HEART.card());
		store.add("a", HEART);
		assertFalse(restarted().get("a").isUnseen(HEART.card()));
	}

	@Test
	void markedCardCountsAndCanBeTakenBack() {
		CollectionStore store = restarted();
		store.mark("a", HEART.card());
		store.mark("a", HEART.card());
		assertEquals(1, restarted().get("a").timesFound(HEART.card()));
		assertFalse(store.get("a").isUnseen(HEART.card()));
		store.add("a", HEART);
		assertEquals(2, store.get("a").timesFound(HEART.card()));
		store.unmark("a", HEART.card());
		assertEquals(List.of(HEART), restarted().get("a").dropsOf(HEART.card()));
		assertEquals(1, restarted().get("a").timesFound(HEART.card()));
	}
}
