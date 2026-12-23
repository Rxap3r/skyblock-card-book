package io.github.rxap3r.skyblockcardbook.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.List;
import org.junit.jupiter.api.Test;

class MigrationsTest {
	private final Migrations migrations = new Migrations(List.of(json -> add(json, "a"), json -> add(json, "b")));

	private static JsonObject add(JsonObject json, String text) {
		json.addProperty("steps", json.get("steps").getAsString() + text);
		return json;
	}

	private String stepsFrom(int version) {
		return migrations.read("{\"version\": " + version + ", \"steps\": \"\"}").get("steps").getAsString();
	}

	@Test
	void onlyMissingStepsRunAndInOrder() {
		assertEquals("ab", stepsFrom(1));
		assertEquals("b", stepsFrom(2));
		assertEquals("", stepsFrom(3));
	}

	@Test
	void newerAndDamagedFilesAreRefused() {
		assertThrows(Migrations.NewerVersionException.class, () -> stepsFrom(4));
		for (String damaged : List.of("", "[]", "{}", "{\"version\": 1", "{\"version\": 0}")) {
			assertThrows(JsonParseException.class, () -> migrations.read(damaged), damaged);
		}
	}
}
