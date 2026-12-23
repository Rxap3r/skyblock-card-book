package io.github.rxap3r.skyblockcardbook.storage;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Writes the player's files so that a crash never leaves half a file. */
public final class SafeFile {
	private SafeFile() {
	}

	/** Writes the new version next to the old file and then swaps it in. */
	public static void write(Path file, String text) throws IOException {
		Files.createDirectories(file.getParent());
		String name = file.getFileName().toString();
		Path temporary = file.resolveSibling(name.substring(0, name.lastIndexOf('.')) + ".tmp");
		Files.writeString(temporary, text);
		try {
			Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	/** Renames a file that can't be read, so it is kept but no longer in the way. */
	public static void putAside(Path damaged) throws IOException {
		String name = damaged.getFileName().toString();
		Files.move(damaged, damaged.resolveSibling(
				name.substring(0, name.lastIndexOf('.')) + ".damaged-" + System.currentTimeMillis()));
	}
}
