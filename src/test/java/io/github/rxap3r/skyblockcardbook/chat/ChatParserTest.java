package io.github.rxap3r.skyblockcardbook.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ChatParserTest {
	private static Optional<DropMessage> drop(String raw) {
		return ChatParser.drop(ChatParser.withoutFormatting(raw), "Steve");
	}

	@Test
	void slayerDropInBrackets() {
		assertEquals(Optional.of(new DropMessage("VERY RARE DROP", "Revenant Catalyst", 1, 208.0, false)), drop(
				"§5§lVERY RARE DROP!  §r§7(§r§f§r§5Revenant Catalyst§r§7) §r§b(+§r§b208% §r§b✯ Magic Find§r§b)"));
	}

	@Test
	void amountIsNotPartOfTheName() {
		assertEquals(Optional.of(new DropMessage("RARE DROP", "Foul Flesh", 3, 139.5, false)),
				drop("§b§lRARE DROP! §r§7(§r§f§r§73x §r§f§r§9Foul Flesh§r§7) §r§b(+139.5 ✯ Magic Find)"));
	}

	@Test
	void dropWithoutBrackets() {
		assertEquals(Optional.of(new DropMessage("RARE DROP", "Scythe Blade", 1, 1210.0, false)),
				drop("§6§lRARE DROP! §r§6Scythe Blade §r§b(+1,210% ✯ Magic Find)"));
	}

	@Test
	void dropWithoutMagicFind() {
		assertEquals(Optional.of(new DropMessage("CRAZY RARE DROP", "Pocket Espresso Machine", 1, null, false)),
				drop("§d§lCRAZY RARE DROP!  §r§7(§r§f§r§fPocket Espresso Machine§r§7)"));
		assertEquals(Optional.of(new DropMessage("INSANE DROP", "Warden Heart", 1, null, false)),
				drop("INSANE DROP! (Warden Heart)"));
	}

	@Test
	void onlyTheOwnDyeCounts() {
		assertEquals(Optional.of(new DropMessage("DYE", "Matcha Dye", 1, null, false)),
				drop("§d§lWOW! §b[MVP§c+§b] Steve §6found a §2Matcha Dye §8#12§6!"));
		assertTrue(drop("WOW! [VIP] Alex found Matcha Dye #13!").isEmpty());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"[MVP+] Alex: RARE DROP! (Warden Heart)",
			"Party > Alex: VERY RARE DROP! (Warden Heart) (+300% ✯ Magic Find)",
			"Guild > Alex: INSANE DROP! (Warden Heart)",
			"Alex has obtained [Lvl 1] Bal!",
			"[VIP] Alex: Steve has obtained [Lvl 1] Bal!",
			"RARE REWARD! Alex found a Recombobulator 3000 in their Obsidian Chest!",
			"RARE! +5,000 Coins gift with [MVP+] Alex!",
			"RARE DROP",
			"NICE! SLAYER BOSS SLAIN!"})
	void otherMessagesAreNoDrops(String message) {
		assertTrue(drop(message).isEmpty());
	}

	@Test
	void profileNameAndId() {
		assertEquals(Optional.of("Apple"), ChatParser.profileName("You are playing on profile: Apple"));
		assertEquals(Optional.of("Pear"), ChatParser.profileName("Your profile was changed to: Pear (Co-op)"));
		assertEquals(Optional.of("00000000-0000-4000-8000-00000000000a"),
				ChatParser.profileId("Profile ID: 00000000-0000-4000-8000-00000000000A"));
		assertTrue(ChatParser.profileId("Profile ID: ../../somewhere").isEmpty());
	}

	private static void assertDrop(String label, String item, int amount, Double magicFind, String raw) {
		DropMessage found = drop(raw).orElseThrow();
		assertEquals(new DropMessage(label, item, amount, magicFind, found.isLoot()), found);
	}

	@Test
	void pets() {
		assertDrop("PET DROP", "Baby Yeti Pet", 1, 168.0,
				"§6§lPET DROP! §r§5Baby Yeti §r§b(+§r§b168% §r§b✯ Magic Find§r§b)");
		assertDrop("PET DROP", "Slug Pet", 1, null, "PET DROP! Slug (+1300☘)");
		assertDrop("PET DROP", "Rat Pet", 1, null, "PET DROP! Rat");
		assertDrop("PET DROP", "Bal Pet", 1, null, "[MVP+] Steve has obtained [Lvl 1] Bal!");
		assertDrop("GREAT CATCH", "Squid Pet", 1, null, "GREAT CATCH! You caught a [Lvl 1] Squid!");
	}

	@Test
	void ownChestRewards() {
		assertDrop("RARE REWARD", "Necron's Handle", 1, null,
				"RARE REWARD! Steve found a Necron's Handle in their Bedrock Chest!");
		assertDrop("RARE REWARD", "One For All I", 1, null,
				"RARE REWARD! [VIP] Steve found an Enchanted Book (One For All I) in their Bedrock Chest!");
	}

	@Test
	void giftsAndDigging() {
		assertDrop("SWEET GIFT", "Snow Suit Helmet", 1, null,
				"§e§lSWEET! §r§5Snow Suit Helmet §r§egift with §r§b[MVP§r§4+§r§b] Alex§r§f§r§e!");
		assertDrop("RARE DROP", "Griffin Feather", 1, null, "RARE DROP! You dug out a Griffin Feather!");
	}

	@Test
	void textBehindTheNameIsNotPartOfIt() {
		assertDrop("RARE DROP", "Mutant Nether Wart", 9, null, "RARE DROP! Mutant Nether Wart x9 (+134)");
		assertDrop("RARE DROP", "Not Just a Pest Vinyl", 1, null, "RARE DROP! Not Just a Pest Vinyl (Cocoaleech)");
		assertDrop("RARE DROP", "Sorrow", 1, 210.0, "RARE DROP! Sorrow (+210% ✯ Magic Find)");
	}
}
