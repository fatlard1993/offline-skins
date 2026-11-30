package justfatlard.offline_skins;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** What a search box holds, as words, and which names hold every one of them. */
public final class SearchWords {
	private SearchWords() {}

	/** Words searched online at most, each its own trip to MineSkin. */
	public static final int MOST_ONLINE = 3;

	/** The distinct words typed, lowercased, in the order typed. */
	public static List<String> of(String query) {
		Set<String> words = new LinkedHashSet<>();
		for (String word : query.trim().toLowerCase(Locale.ROOT).split("\\s+")) if (!word.isEmpty()) words.add(word);
		return List.copyOf(words);
	}

	/**
	 * The words worth asking MineSkin for: long enough, longest first, as a long word narrows its
	 * gallery most. Its filter matches whole words only, so a short one would find little.
	 */
	public static List<String> online(List<String> words, int least) {
		List<String> asked = new ArrayList<>();
		for (String word : words) if (word.length() >= least) asked.add(word);
		asked.sort((a, b) -> b.length() - a.length());
		return asked.size() > MOST_ONLINE ? List.copyOf(asked.subList(0, MOST_ONLINE)) : List.copyOf(asked);
	}

	/** True when the name holds every word, anywhere and in any order. */
	public static boolean matches(String name, List<String> words) {
		String lower = name.toLowerCase(Locale.ROOT);
		for (String word : words) if (!lower.contains(word)) return false;
		return true;
	}

	/** True when the name begins with the first word, which puts it ahead of the rest. */
	public static boolean leads(String name, List<String> words) {
		return !words.isEmpty() && name.toLowerCase(Locale.ROOT).startsWith(words.get(0));
	}
}
