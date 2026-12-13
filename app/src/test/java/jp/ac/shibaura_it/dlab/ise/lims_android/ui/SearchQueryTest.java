package jp.ac.shibaura_it.dlab.ise.lims_android.ui;

import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class SearchQueryTest {
    @Test
    public void managementNumberUsesExactSearchAndIgnoresPreviousGenre() {
        Map<String, String> query = SearchActivity.buildSearchQueryMap(
                SearchActivity.SearchMode.MANAGEMENT_NUMBER, "OFS-20250901-0001", 12L);

        assertEquals(Collections.singletonMap("management_number", "OFS-20250901-0001"), query);
    }

    @Test
    public void keywordSearchSendsGenreWhenSelected() {
        Map<String, String> query = SearchActivity.buildSearchQueryMap(
                SearchActivity.SearchMode.KEYWORD, "ThinkPad X1", 12L);
        Map<String, String> expected = new HashMap<>();
        expected.put("q", "ThinkPad X1");
        expected.put("genre_id", "12");

        assertEquals(expected, query);
    }

    @Test
    public void keywordSearchOmitsGenreWhenAllGenresAreSelected() {
        Map<String, String> query = SearchActivity.buildSearchQueryMap(
                SearchActivity.SearchMode.KEYWORD, "レンズ", null);

        assertEquals(Collections.singletonMap("q", "レンズ"), query);
    }
}
