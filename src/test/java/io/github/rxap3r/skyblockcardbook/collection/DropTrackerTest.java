package io.github.rxap3r.skyblockcardbook.collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rxap3r.skyblockcardbook.cards.CardLibrary;
import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DropTrackerTest {
	private static final String APPLE = "00000000-0000-4000-8000-00000000000a";
	private static final String PEAR = "00000000-0000-4000-8000-00000000000b";

	@TempDir
	Path folder;
	private Instant now = Instant.parse("2026-01-31T18:00:00Z");
	private CollectionStore store;
	private DropTracker tracker;
	private final List<FoundCard> found = new ArrayList<>();

	@BeforeEach
	void start() {
		store = new CollectionStore(folder, message -> { });
		InstantSource time = () -> now;
		tracker = new DropTracker(CardLibrary.load("slayer"), store, time.withZone(ZoneOffset.UTC), found::add);
	}

	private void messages(String... messages) {
		for (String message : messages) {
			tracker.onServerMessage(message, "Steve");
		}
	}

	private List<String> itemsOf(String profile) {
		return store.get(profile).drops().stream().map(Drop::item).toList();
	}

	@Test
	void dropIsSavedWithAllDetails() {
		messages("§aYou are playing on profile: §eApple", "§8Profile ID: " + APPLE,
				"§d§lCRAZY RARE DROP!  §7(§6Warden Heart§7) §b(+208% ✯ Magic Find)");
		assertEquals(List.of(new Drop("2026-01-31T18:00:00Z", "Warden Heart", 1, "revenant_horror/warden_heart",
				"CRAZY RARE DROP", 208.0)), store.get(APPLE).drops());
		assertEquals("Apple", tracker.currentCollection().profileName());
	}

	@Test
	void everyProfileHasItsOwnCollection() {
		messages("You are playing on profile: Apple", "Profile ID: " + APPLE, "RARE DROP! (Furball)");
		now = now.plus(Duration.ofMinutes(5));
		messages("Your profile was changed to: Pear (Co-op)", "Profile ID: " + PEAR, "RARE DROP! (Fly Swatter)");
		assertEquals(List.of("Furball"), itemsOf(APPLE));
		assertEquals(List.of("Fly Swatter"), itemsOf(PEAR));
	}

	@Test
	void idMayComeBeforeTheName() {
		messages("Profile ID: " + APPLE, "You are playing on profile: Apple", "RARE DROP! (Furball)");
		assertEquals(List.of("Furball"), itemsOf(APPLE));
		assertEquals("Apple", store.get(APPLE).profileName());
	}

	@Test
	void dropNeverGoesToThePreviousProfile() {
		messages("You are playing on profile: Apple", "Profile ID: " + APPLE);
		now = now.plus(Duration.ofMinutes(5));
		messages("Your profile was changed to: Pear", "RARE DROP! (Furball)");
		assertTrue(itemsOf(APPLE).isEmpty());
		assertEquals(List.of("Furball"), itemsOf(DropTracker.UNKNOWN_PROFILE));
	}

	@Test
	void dropWithoutACardIsStillRecorded() {
		messages("Profile ID: " + APPLE, "RARE DROP! (Foul Flesh)");
		assertEquals(List.of("Foul Flesh"), itemsOf(APPLE));
		assertEquals(null, store.get(APPLE).drops().getFirst().card());
	}

	@Test
	void lastPlayedProfileIsShownAfterLeaving() {
		messages("Profile ID: " + APPLE, "RARE DROP! (Furball)");
		tracker.onDisconnect();
		assertEquals(APPLE, tracker.currentCollection().profileId());
	}

	@Test
	void onlyDropsWithACardAreRevealed() {
		messages("Profile ID: " + APPLE, "RARE DROP! (Foul Flesh)", "RARE DROP! (Furball)", "RARE DROP! (Furball)");
		assertEquals(List.of("Furball", "Furball"), found.stream().map(card -> card.card().name()).toList());
		assertEquals(List.of(1, 2), found.stream().map(FoundCard::timesDropped).toList());
	}
}
