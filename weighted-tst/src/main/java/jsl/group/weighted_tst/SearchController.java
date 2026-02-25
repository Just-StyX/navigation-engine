package jsl.group.weighted_tst;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    // Serves the search-page.html Thymeleaf template
    @GetMapping
    public String index() {
        return "search-page";
    }

    // JSON API - Updated return type to List<SearchResult>
    @GetMapping("/api/suggest")
    @ResponseBody
    public List<SearchResult> suggest(@RequestParam String q,
                                      @RequestParam(defaultValue = "false") boolean fuzzy) {
        // Validation: Don't search for very short queries
        if (q == null || q.trim().length() < 2) {
            return List.of();
        }

        // Now returns objects like [{ "word": "apple", "url": "/products/apple" }, ...]
        return fuzzy ? searchService.getFuzzySuggestions(q) : searchService.getSuggestions(q);
    }

    // Endpoint called by JavaScript when a user clicks a result
    @PostMapping("/api/boost")
    @ResponseBody
    public void boostWord(@RequestParam String q) {
        if (q != null && !q.isEmpty()) {
            searchService.boost(q);
        }
    }

    @GetMapping("/results")
    public String showResults(@RequestParam String q, Model model) {
        model.addAttribute("query", q);

        // In a real app, you'd fetch database results here.
        // For now, let's just show what they searched for.
        return "results-page";
    }
}
