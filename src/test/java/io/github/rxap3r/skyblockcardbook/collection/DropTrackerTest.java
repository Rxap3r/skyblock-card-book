package io.github.rxap3r.skyblockcardbook.collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import io.github.rxap3r.skyblockcardbook.pickup.Pickup;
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
		tracker = new DropTracker(AllCards.load(), store, time.withZone(ZoneOffset.UTC), found::add);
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
		assertEquals(List.of("Furball"), itemsOf(ProfileCollection.UNKNOWN_PROFILE));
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
		assertEquals(List.of(1, 2), found.stream().map(FoundCard::timesFound).toList());
	}

	/** The loot list names the item, and the game also sends a message for the rare find. */
	@Test
	void oneDropInTwoMessagesCountsOnce() {
		messages("Profile ID: " + APPLE, "  VANGUARD CORPSE LOOT!", "    Glacite Powder x500",
				"    Skeleton Key", "    Shattered Locket", "▬".repeat(64), "RARE DROP! Skeleton Key");
		assertEquals(List.of("Skeleton Key", "Shattered Locket"), itemsOf(APPLE));
		assertEquals(2, found.size());
	}

	@Test
	void theSameMessageTwiceIsTwoDrops() {
		messages("Profile ID: " + APPLE, "RARE DROP! Sorrow", "RARE DROP! Sorrow");
		assertEquals(List.of("Sorrow", "Sorrow"), itemsOf(APPLE));
	}

	@Test
	void theSameItemLaterIsAnotherDrop() {
		messages("Profile ID: " + APPLE, "RARE DROP! Skeleton Key");
		now = now.plus(Duration.ofSeconds(10));
		messages("  VANGUARD CORPSE LOOT!", "    Skeleton Key");
		assertEquals(List.of("Skeleton Key", "Skeleton Key"), itemsOf(APPLE));
	}

	@Test
	void leavingTheServerEndsALootList() {
		messages("Profile ID: " + APPLE, "  VANGUARD CORPSE LOOT!");
		tracker.onDisconnect();
		messages("Profile ID: " + APPLE, "    Skeleton Key");
		assertTrue(itemsOf(APPLE).isEmpty());
	}

	private void pickUp(String item, boolean isSure) {
		tracker.onPickup(new Pickup(item, isSure));
	}

	@Test
	void pickedUpGearCountsEveryTime() {
		messages("Profile ID: " + APPLE);
		pickUp("Superior Dragon Helmet", true);
		pickUp("Superior Dragon Helmet", true);
		pickUp("Potato", true);
		assertEquals(List.of("Superior Dragon Helmet", "Superior Dragon Helmet"), itemsOf(APPLE));
	}

	@Test
	void stacksCountOnlyForAMissingCard() {
		messages("Profile ID: " + APPLE);
		pickUp("Dragon Claw", false);
		pickUp("Dragon Claw", false);
		assertEquals(List.of("Dragon Claw"), itemsOf(APPLE));
	}

	@Test
	void announcedDropIsNotCountedAgainWhenPickedUp() {
		messages("Profile ID: " + APPLE, "RARE DROP! Ender Helmet");
		now = now.plus(Duration.ofMinutes(1));
		pickUp("Ender Helmet", true);
		assertEquals(1, itemsOf(APPLE).size());
		pickUp("Ender Helmet", true);
		assertEquals(2, itemsOf(APPLE).size());
	}

	@Test
	void chatMayComeAfterThePickup() {
		messages("Profile ID: " + APPLE);
		pickUp("Shadow Fury", true);
		messages("RARE REWARD! Steve found a Shadow Fury in their Bedrock Chest!");
		assertEquals(1, itemsOf(APPLE).size());
	}

	@Test
	void nothingIsPickedUpWithoutAProfile() {
		pickUp("Superior Dragon Helmet", true);
		assertTrue(itemsOf(ProfileCollection.UNKNOWN_PROFILE).isEmpty());
	}
}
