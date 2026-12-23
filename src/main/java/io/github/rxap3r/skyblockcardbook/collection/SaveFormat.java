package io.github.rxap3r.skyblockcardbook.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.function.UnaryOperator;

/** Turns a collection into the text of its file and back. */
final class SaveFormat {
	/**
	 * Step 1 turns version 1 into version 2, and so on. To change the saved data, add a step at the
	 * end with a test. Never change or remove an old step.
	 */
	private static final List<UnaryOperator<JsonObject>> MIGRATIONS = List.of();
	static final int VERSION = MIGRATIONS.size() + 1;

	private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

	private SaveFormat() {
	}

	private record SavedCollection(int version, String profileId, String profileName, List<Drop> drops) {
	}

	/** The file was written by a newer version of the mod, so it must not be touched. */
	static final class NewerVersionException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		NewerVersionException(int version) {
			super("The collection has format " + version + ", this version of the mod only knows " + VERSION);
		}
	}

	static String write(ProfileCollection collection) {
		return GSON.toJson(new SavedCollection(VERSION, collection.profileId(), collection.profileName(),
				collection.drops()));
	}

	/** @throws JsonParseException if the text is damaged */
	static ProfileCollection read(String text) {
		try {
			JsonObject json = JsonParser.parseString(text).getAsJsonObject();
			int version = json.get("version").getAsInt();
			if (version > VERSION) {
				throw new NewerVersionException(version);
			}
			for (int step = version; step < VERSION; step++) {
				json = MIGRATIONS.get(step - 1).apply(json);
			}
			SavedCollection saved = GSON.fromJson(json, SavedCollection.class);
			if (saved.profileId() == null || saved.drops() == null || saved.drops().contains(null)) {
				throw new JsonParseException("Parts of the collection are missing");
			}
			return new ProfileCollection(saved.profileId(), saved.profileName(), saved.drops());
		} catch (JsonParseException | NewerVersionException e) {
			throw e;
		} catch (RuntimeException e) {
			throw new JsonParseException("Not a collection", e);
		}
	}
}
