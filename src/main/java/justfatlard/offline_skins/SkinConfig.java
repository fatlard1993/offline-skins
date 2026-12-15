package justfatlard.offline_skins;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Where skins come from, and whether to go looking when there is no file.
 *
 * <p>Written out with its own explanation the first time it is missing, because the thing an admin
 * most needs to know - that a skin is a PNG named after the player, dropped in a folder - is not
 * something they should have to find in a readme.
 */
public final class SkinConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger(Main.MOD_ID);
	private static final String FILE = "offline-skins.properties";

	private static final String DEFAULTS = """
		# Offline Skins
		#
		# Put a 64x64 skin PNG in the skins folder named after the player: Steve.png
		# Names are matched without regard to case.
		#
		# For the three-pixel-arm model, name it Steve.slim.png instead.

		# When no file matches, look the player up by name and use the skin they really own.
		# Turn this off to use files only; a player without one keeps the default skin.
		mojang_fallback=true

		# Where the PNGs live, relative to the config directory.
		skins_directory=offline-skins

		# How long a skin fetched from Mojang is remembered. Files are always re-read, so a skin
		# you drop in the folder takes effect on the player's next join whatever this says.
		#
		#   forever - written to a cache folder and never fetched twice, across restarts too.
		#             Optimises for no refetches; costs a few KB on disk per player, forever.
		#             Also the only setting under which a player's head keeps their face after
		#             they leave: cached skins are handed out at startup, owner present or not.
		#   session - kept only while the player is connected. Optimises for no accumulation;
		#             costs one fetch per join.
		#   off     - fetched every time. For testing.
		skin_cache=forever

		# Let players pick their own skin in-game with /skin: any skin in the folders above, or,
		# with mojang_fallback on, the skin any account owns, looked up by name. A pick wins over
		# a file named after the player. Turn this off and everyone wears what the folders say.
		player_choice=true

		# Let players bring a skin of their own with /skin link <url>: a link to any 64x64 skin
		# PNG, fetched by the server and kept for that player alone, beside the skins folder in
		# <skins_directory>-uploads. Needs player_choice on. Turn this off and the server fetches
		# no player's links; uploads already kept stay on disk, unused.
		player_uploads=true

		# Let players search skins online from the /skin picker, by a word in their name, from
		# MineSkin's public gallery. Needs player_choice on. A skin worn from there is kept in
		# <skins_directory>-online. Turn this off and the picker searches only the folders.
		online_search=true
		""";

	/** What to do with a skin once it has been fetched. */
	public enum Cache {
		/** Kept on disk, so a restart does not send everyone back to Mojang. */
		FOREVER,
		/** Kept in memory until the player leaves. */
		SESSION,
		/** Not kept at all. */
		OFF
	}

	private static boolean mojangFallback = true;
	private static String skinsDirectory = "offline-skins";
	private static Cache cache = Cache.FOREVER;
	private static boolean playerChoice = true;
	private static boolean playerUploads = true;
	private static boolean onlineSearch = true;

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE);

		try {
			if (!Files.exists(path)) {
				Files.createDirectories(path.getParent());
				Files.writeString(path, DEFAULTS);
			}

			Properties properties = new Properties();
			try (var in = Files.newInputStream(path)) {
				properties.load(in);
			}
			mojangFallback = Boolean.parseBoolean(
				properties.getProperty("mojang_fallback", "true"));
			skinsDirectory = properties.getProperty("skins_directory", "offline-skins");
			cache = readCache(properties.getProperty("skin_cache", "forever"));
			playerChoice = Boolean.parseBoolean(properties.getProperty("player_choice", "true"));
			playerUploads = Boolean.parseBoolean(properties.getProperty("player_uploads", "true"));
			onlineSearch = Boolean.parseBoolean(properties.getProperty("online_search", "true"));
		} catch (IOException e) {
			Main.LOGGER.warn("Could not read {} - using defaults", FILE, e);
		}

		try {
			Files.createDirectories(skinsDir());
			if (cache == Cache.FOREVER) Files.createDirectories(cacheDir());
		} catch (IOException e) {
			Main.LOGGER.warn("Could not create the skins directory", e);
		}
	}

	private static Cache readCache(String value) {
		try {
			return Cache.valueOf(value.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			Main.LOGGER.warn("Unknown skin_cache '{}' - using forever", value);
			return Cache.FOREVER;
		}
	}

	public static boolean mojangFallback() {
		return mojangFallback;
	}

	public static Cache cache() {
		return cache;
	}

	public static boolean playerChoice() {
		return playerChoice;
	}

	/** Whether players may bring their own skin by a link; never without {@link #playerChoice()}. */
	public static boolean playerUploads() {
		return playerChoice && playerUploads;
	}

	/** Whether the picker searches online; never without {@link #playerChoice()}. */
	public static boolean onlineSearch() {
		return playerChoice && onlineSearch;
	}

	/** Where skins worn from an online search are kept, by texture hash. */
	public static Path onlineDir() {
		return skinsDir().resolveSibling(skinsDirectory + "-online");
	}

	/** Where each player's own skin is kept, by UUID, beside the admin's folder for the reason the cache is. */
	public static Path uploadsDir() {
		return skinsDir().resolveSibling(skinsDirectory + "-uploads");
	}

	/**
	 * Where fetched skins are kept, beside the folder an admin puts their own in rather than inside
	 * it: a cached copy is not something anybody chose, and mixing the two would make the folder
	 * fill with faces nobody put there.
	 */
	public static Path cacheDir() {
		return skinsDir().resolveSibling(skinsDirectory + "-cache");
	}

	public static Path skinsDir() {
		return FabricLoader.getInstance().getConfigDir().resolve(skinsDirectory);
	}

	/**
	 * Write one value back into the config file, keeping the file's comments and order: the
	 * line for the key is replaced where it stands, or added at the end when it is missing.
	 */
	private static void store(String key, String value) {
		try {
			java.nio.file.Path path = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve(FILE);
			java.util.List<String> lines = java.nio.file.Files.exists(path)
				? new java.util.ArrayList<>(java.nio.file.Files.readAllLines(path))
				: new java.util.ArrayList<>();
			boolean found = false;
			for (int i = 0; i < lines.size(); i++) {
				if (lines.get(i).trim().startsWith(key + "=") || lines.get(i).trim().startsWith(key + " =")) {
					lines.set(i, key + "=" + value);
					found = true;
				}
			}
			if (!found) lines.add(key + "=" + value);
			java.nio.file.Files.createDirectories(path.getParent());
			java.nio.file.Files.write(path, lines);
		} catch (java.io.IOException e) {
			LOGGER.warn("Could not write config", e);
		}
	}

	public static void setMojangFallback(boolean on) { mojangFallback = on; store("mojang_fallback", String.valueOf(on)); }
	public static void setPlayerChoice(boolean on) { playerChoice = on; store("player_choice", String.valueOf(on)); }
	public static void setPlayerUploads(boolean on) { playerUploads = on; store("player_uploads", String.valueOf(on)); }
	public static void setOnlineSearch(boolean on) { onlineSearch = on; store("online_search", String.valueOf(on)); }
	public static void setCache(Cache value) { cache = value; store("skin_cache", value.name().toLowerCase(java.util.Locale.ROOT)); }

	/** The file's knobs in the mod menu, for ops. */
	public static void menu() {
		var group = justfatlard.pandorical.api.PandoricalApi.settings().serverGroup(Main.MOD_ID, "Offline Skins");
		group.toggle("mojangFallback", "Fetch skins from Mojang", true)
			.describe("When no skin file matches, ask Mojang for the player's real one")
			.backedBy(player -> mojangFallback(), (player, v) -> setMojangFallback(v));
		java.util.Map<String, String> caches = new java.util.LinkedHashMap<>();
		for (Cache mode : Cache.values()) {
			caches.put(mode.name().toLowerCase(java.util.Locale.ROOT), mode.name().charAt(0) + mode.name().substring(1).toLowerCase(java.util.Locale.ROOT));
		}
		group.choice("cache", "Keep fetched skins", caches, "forever")
			.describe("Forever keeps them on disk, so the server or world starting again fetches nothing; Session until the player leaves")
			.backedBy(player -> cache().name().toLowerCase(java.util.Locale.ROOT),
				(player, v) -> setCache(Cache.valueOf(v.toUpperCase(java.util.Locale.ROOT))));
		group.toggle("playerChoice", "Players pick their skin", true)
			.describe("Let players choose a skin in-game with /skin")
			.backedBy(player -> playerChoice(), (player, v) -> setPlayerChoice(v));
		group.toggle("playerUploads", "Players bring their own skin", true)
			.describe("Let players wear any skin PNG by a link, with /skin link")
			.backedBy(player -> playerUploads, (player, v) -> setPlayerUploads(v));
		group.toggle("onlineSearch", "Search skins online", true)
			.describe("Let the /skin picker find skins by name in MineSkin's public gallery")
			.backedBy(player -> onlineSearch, (player, v) -> setOnlineSearch(v));
	}

}
