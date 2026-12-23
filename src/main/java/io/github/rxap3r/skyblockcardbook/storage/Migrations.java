package io.github.rxap3r.skyblockcardbook.storage;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * The numbered steps that bring a saved file up to date. Step 1 turns version 1 into version 2, and
 * so on. To change a file's shape, add a step at the end with a test. Never change or remove an old step.
 */
public record Migrations(List<UnaryOperator<JsonObject>> steps) {
	/** The file was written by a newer version of the mod, so it must not be touched. */
	public static final class NewerVersionException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		NewerVersionException(int version, int known) {
			super("The file has format " + version + ", this version of the mod only knows " + known);
		}
	}

	/** The version that is written today. */
	public int version() {
		return steps.size() + 1;
	}

	/**
	 * Reads a file's text and applies the steps it still needs.
	 *
	 * @throws JsonParseException    if the text is damaged
	 * @throws NewerVersionException if a newer version of the mod wrote it
	 */
	public JsonObject read(String text) {
		try {
			JsonObject json = JsonParser.parseString(text).getAsJsonObject();
			int version = json.get("version").getAsInt();
			if (version > version()) {
				throw new NewerVersionException(version, version());
			}
			for (int step = version; step < version(); step++) {
				json = steps.get(step - 1).apply(json);
			}
			return json;
		} catch (JsonParseException | NewerVersionException e) {
			throw e;
		} catch (RuntimeException e) {
			throw new JsonParseException("Not a file of this mod", e);
		}
	}
}
