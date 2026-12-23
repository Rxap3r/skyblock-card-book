package io.github.rxap3r.skyblockcardbook.reveal;

import io.github.rxap3r.skyblockcardbook.chat.ChatParser;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** Tells from the sidebar whether the player's own slayer boss is alive. */
final class BossFight {
	/** Hypixel's text below the name of the boss, see docs/ARCHITECTURE.md. */
	private static final String BOSS_IS_ALIVE = "Slay the boss!";
	private static final int CHECK_EVERY = 250;

	private long lastCheck = Long.MIN_VALUE / 2;
	private boolean on;

	boolean isOn(Minecraft client, long now) {
		if (now - lastCheck >= CHECK_EVERY) {
			lastCheck = now;
			on = client.level != null && isFight(sidebar(client.level.getScoreboard()));
		}
		return on;
	}

	static boolean isFight(List<String> sidebar) {
		return sidebar.stream().anyMatch(line -> ChatParser.withoutFormatting(line).contains(BOSS_IS_ALIVE));
	}

	/** Servers write a line of the sidebar partly into the name and partly into the team around it. */
	static List<String> sidebar(Scoreboard scoreboard) {
		Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
		if (objective == null) {
			return List.of();
		}
		return scoreboard.listPlayerScores(objective).stream()
				.map(line -> PlayerTeam.formatNameForTeam(scoreboard.getPlayersTeam(line.owner()),
						line.display() == null ? Component.literal(line.owner()) : line.display()).getString())
				.toList();
	}
}
