package io.github.rxap3r.skyblockcardbook.pickup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import io.github.rxap3r.skyblockcardbook.pickup.PickupDetector.Source;
import org.junit.jupiter.api.Test;

class PickupDetectorTest {
	private static final HeldItem HELMET = new HeldItem("Superior Dragon Helmet", "a", 1);
	private static final HeldItem OTHER_HELMET = new HeldItem("Superior Dragon Helmet", "b", 1);
	private final PickupDetector detector = new PickupDetector();

	private List<String> newItems(Source source, HeldItem... inventory) {
		return detector.update(List.of(inventory), source).stream().map(Pickup::item).toList();
	}

	@Test
	void everyNewItemCountsOnce() {
		assertEquals(List.of(), newItems(Source.OTHER));
		assertEquals(List.of("Superior Dragon Helmet"), newItems(Source.WORLD, HELMET));
		assertEquals(List.of(), newItems(Source.WORLD, HELMET));
		assertEquals(List.of("Superior Dragon Helmet"), newItems(Source.WORLD, HELMET, OTHER_HELMET));
	}

	@Test
	void whatThePlayerHadBeforeIsNoDrop() {
		newItems(Source.OTHER, HELMET);
		assertEquals(List.of(), newItems(Source.WORLD, HELMET));
	}

	@Test
	void droppingAnItemAndTakingItBackIsNoDrop() {
		newItems(Source.WORLD, HELMET);
		newItems(Source.WORLD);
		assertEquals(List.of(), newItems(Source.WORLD, HELMET));
	}

	@Test
	void boughtItemsAreNoDrops() {
		assertEquals(List.of(), newItems(Source.OTHER, HELMET));
		assertEquals(List.of(), newItems(Source.WORLD, HELMET));
	}

	@Test
	void rewardChestsCount() {
		assertEquals(List.of("Superior Dragon Helmet"), newItems(Source.REWARD_CHEST, HELMET));
	}

	@Test
	void aStackIsOnlyNewWhenItGrows() {
		newItems(Source.OTHER, new HeldItem("Dragon Claw", null, 2));
		assertEquals(List.of(), newItems(Source.WORLD, new HeldItem("Dragon Claw", null, 1)));
		assertEquals(List.of(), newItems(Source.WORLD, new HeldItem("Dragon Claw", null, 2)));
		assertEquals(List.of("Dragon Claw"), newItems(Source.WORLD, new HeldItem("Dragon Claw", null, 1), new HeldItem("Dragon Claw", null, 2)));
	}

	@Test
	void namesAreLikeInChat() {
		assertEquals("Ender Dragon Pet", InventoryWatcher.cardName("§7[Lvl 1] §6Ender Dragon", List.of()));
		assertEquals("Legion I", InventoryWatcher.cardName("Enchanted Book",
				List.of("§8Combinable in Anvil", "", "§d§lLegion I", "§7Increases most of your stats.")));
		assertEquals("Enchanted Book", InventoryWatcher.cardName("Enchanted Book", List.of("Legion I", "Swarm I")));
	}

	@Test
	void knowsRewardChests() {
		assertTrue(InventoryWatcher.isRewardChest("Bedrock Chest"));
		assertTrue(InventoryWatcher.isRewardChest("Paid Chest"));
		assertFalse(InventoryWatcher.isRewardChest("Large Chest"));
		assertFalse(InventoryWatcher.isRewardChest("Ender Chest (1/9)"));
	}
}
