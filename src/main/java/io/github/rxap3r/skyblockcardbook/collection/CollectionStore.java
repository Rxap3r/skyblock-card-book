package io.github.rxap3r.skyblockcardbook.collection;

import com.google.gson.JsonParseException;
import io.github.rxap3r.skyblockcardbook.SkyBlockCardBook;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Loads and saves collections, one file per profile. A new version is written next to the old file
 * and then swapped in, so a crash never leaves half a file. The last few days are kept as backups.
 */
public final class CollectionStore {
	static final int BACKUPS_KEPT = 7;
	private static final String ENDING = ".json";

	private final Path folder;
	private final Path backups;
	private final Consumer<String> warnPlayer;
	private final Map<String, ProfileCollection> loaded = new HashMap<>();
	private final Set<String> readOnly = new HashSet<>();

	/** @param warnPlayer shows a message to the player when something is wrong with their collection */
	public CollectionStore(Path folder, Consumer<String> warnPlayer) {
		this.folder = folder;
		this.backups = folder.resolve("backups");
		this.warnPlayer = warnPlayer;
	}

	public ProfileCollection get(String profileId) {
		return loaded.computeIfAbsent(profileId, this::load);
	}

	public void add(String profileId, Drop drop) {
		ProfileCollection collection = get(profileId);
		collection.add(drop);
		save(collection);
	}

	public void rename(String profileId, String profileName) {
		ProfileCollection collection = get(profileId);
		if (!profileName.equals(collection.profileName())) {
			collection.setProfileName(profileName);
			save(collection);
		}
	}

	/** The profile that was changed last, to show when the player isn't on SkyBlock. */
	public Optional<String> latestProfile() {
		return filesIn(folder).stream().max(Comparator.comparing(CollectionStore::lastChanged))
				.map(file -> file.getFileName().toString().replace(ENDING, ""));
	}

	private Path fileOf(String profileId) {
		return folder.resolve(profileId + ENDING);
	}

	private ProfileCollection load(String profileId) {
		Path file = fileOf(profileId);
		if (!Files.exists(file)) {
			return new ProfileCollection(profileId, null, List.of());
		}
		try {
			ProfileCollection collection = SaveFormat.read(Files.readString(file));
			backUp(profileId, file);
			return collection;
		} catch (SaveFormat.NewerVersionException e) {
			readOnly.add(profileId);
			SkyBlockCardBook.LOGGER.error("Can't open {}", file, e);
			warnPlayer.accept("Your collection was saved by a newer version of the mod. New drops are not saved"
					+ " until you update SkyBlock Card Book.");
		} catch (JsonParseException e) {
			SkyBlockCardBook.LOGGER.error("{} is damaged", file, e);
			return restore(profileId, file);
		} catch (IOException e) {
			readOnly.add(profileId);
			SkyBlockCardBook.LOGGER.error("Can't read {}", file, e);
			warnPlayer.accept("Your collection can't be opened, so new drops are not saved. Restart the game to try"
					+ " again.");
		}
		return new ProfileCollection(profileId, null, List.of());
	}

	/** Puts the damaged file aside and takes the newest backup that can be read. */
	private ProfileCollection restore(String profileId, Path damaged) {
		try {
			Files.move(damaged, folder.resolve(profileId + ".damaged-" + System.currentTimeMillis()));
		} catch (IOException e) {
			readOnly.add(profileId);
			SkyBlockCardBook.LOGGER.error("Can't put the damaged file {} aside", damaged, e);
		}
		for (Path backup : backupsOf(profileId).reversed()) {
			try {
				ProfileCollection collection = SaveFormat.read(Files.readString(backup));
				save(collection);
				warnPlayer.accept("Your collection file was damaged. It was restored from the backup of "
						+ dateOf(profileId, backup) + ".");
				return collection;
			} catch (IOException | RuntimeException e) {
				SkyBlockCardBook.LOGGER.error("The backup {} can't be used", backup, e);
			}
		}
		warnPlayer.accept("Your collection file is damaged and there is no backup. The damaged file was kept in "
				+ folder + ".");
		return new ProfileCollection(profileId, null, List.of());
	}

	private void save(ProfileCollection collection) {
		String profileId = collection.profileId();
		if (readOnly.contains(profileId)) {
			return;
		}
		Path file = fileOf(profileId);
		Path temporary = folder.resolve(profileId + ".tmp");
		try {
			Files.createDirectories(folder);
			Files.writeString(temporary, SaveFormat.write(collection));
			try {
				Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			SkyBlockCardBook.LOGGER.error("Can't save {}", file, e);
			warnPlayer.accept("Your collection can't be saved. Check that there is free space on your disk.");
		}
	}

	/** One backup per day the profile is played, made before anything is changed. */
	private void backUp(String profileId, Path file) {
		try {
			Files.createDirectories(backups);
			Path today = backups.resolve(profileId + "_" + LocalDate.now() + ENDING);
			if (!Files.exists(today)) {
				Files.copy(file, today);
			}
			List<Path> all = backupsOf(profileId);
			for (Path old : all.subList(0, Math.max(0, all.size() - BACKUPS_KEPT))) {
				Files.delete(old);
			}
		} catch (IOException e) {
			SkyBlockCardBook.LOGGER.warn("Can't back up {}", file, e);
		}
	}

	/** Oldest first: the date in the name sorts correctly. */
	private List<Path> backupsOf(String profileId) {
		return filesIn(backups).stream().filter(file -> file.getFileName().toString().startsWith(profileId + "_"))
				.sorted().toList();
	}

	private static String dateOf(String profileId, Path backup) {
		return backup.getFileName().toString().replace(profileId + "_", "").replace(ENDING, "");
	}

	private static List<Path> filesIn(Path folder) {
		if (!Files.isDirectory(folder)) {
			return List.of();
		}
		try (Stream<Path> files = Files.list(folder)) {
			return files.filter(file -> file.getFileName().toString().endsWith(ENDING)).toList();
		} catch (IOException e) {
			SkyBlockCardBook.LOGGER.error("Can't look into {}", folder, e);
			return List.of();
		}
	}

	private static long lastChanged(Path file) {
		try {
			return Files.getLastModifiedTime(file).toMillis();
		} catch (IOException e) {
			return 0;
		}
	}
}
