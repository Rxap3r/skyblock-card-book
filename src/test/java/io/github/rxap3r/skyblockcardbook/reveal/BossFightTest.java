package io.github.rxap3r.skyblockcardbook.reveal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BossFightTest {
	@Test
	void onlyALivingBossIsAFight() {
		assertTrue(BossFight.isFight(List.of("Slayer Quest", "§4Revenant Horror V", "§eSlay §ethe boss!")));
		assertFalse(BossFight.isFight(List.of("Slayer Quest", "§4Revenant Horror V", "§7(§e120§7/§c500§7) Kills")));
		assertFalse(BossFight.isFight(List.of("Slayer Quest", "§4Revenant Horror V", "§aBoss slain!")));
		assertFalse(BossFight.isFight(List.of()));
	}
}
