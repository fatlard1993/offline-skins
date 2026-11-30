package justfatlard.offline_skins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SearchWordsTest {
	@Test
	void wordsAreSplitLoweredAndDeduplicated() {
		assertEquals(List.of("blue", "dragon"), SearchWords.of("  Blue   DRAGON blue "));
		assertEquals(List.of(), SearchWords.of("   "));
	}

	@Test
	void aNameMatchesWhenItHoldsEveryWordInAnyOrder() {
		List<String> words = SearchWords.of("dragon blue");
		assertTrue(SearchWords.matches("Blue Fire Dragon", words));
		assertFalse(SearchWords.matches("Dragon", words));
	}

	@Test
	void partOfAWordStillMatchesTheServersOwnNames() {
		assertTrue(SearchWords.matches("Dragon-Astral", SearchWords.of("drag")));
	}

	@Test
	void onlyLongEnoughWordsGoOnlineLongestFirstAndAtMostThree() {
		assertEquals(List.of("dragon", "red"), SearchWords.online(SearchWords.of("a red dragon"), 3));
		assertEquals(List.of(), SearchWords.online(SearchWords.of("a an"), 3));
		assertEquals(3, SearchWords.online(SearchWords.of("aaaa bbbbb cccccc ddd"), 3).size());
	}

	@Test
	void aNameStartingWithTheFirstWordLeads() {
		List<String> words = SearchWords.of("fire dragon");
		assertTrue(SearchWords.leads("Fire Dragon", words));
		assertFalse(SearchWords.leads("Blue Fire Dragon", words));
	}
}
