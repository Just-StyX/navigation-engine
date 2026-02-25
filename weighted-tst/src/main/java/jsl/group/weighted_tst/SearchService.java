package jsl.group.weighted_tst;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@Service
public class SearchService {
    private final ThreadSafeWeightedTST tst = new ThreadSafeWeightedTST();
    private final String CSV_PATH = "search_data.csv";

    @PostConstruct
    public void init() {
        File file = new File(CSV_PATH);
        if (file.exists()) {
            loadFromCSV();
        } else {
            seedInitialData();
            saveToCSV();
        }
    }

    private void loadFromCSV() {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(CSV_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Now split for: word,weight,url
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    String word = parts[0];
                    int weight = Integer.parseInt(parts[1]);
                    // Handle optional URL column
                    String url = (parts.length > 2) ? parts[2] : "";
                    tst.insert(word, weight, url);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading CSV: " + e.getMessage());
        }
    }

    @PreDestroy
    public void saveToCSV() {
        // Need to update the TST to export URLs too (see note below)
        Map<String, TstEntry> data = tst.getAllWordsWithDetails();
        try (PrintWriter writer = new PrintWriter(new FileWriter(CSV_PATH))) {
            for (var entry : data.entrySet()) {
                TstEntry details = entry.getValue();
                writer.println(entry.getKey() + "," + details.weight + "," + details.url);
            }
        } catch (IOException e) {
            System.err.println("Error saving CSV: " + e.getMessage());
        }
    }

    public void boost(String word) {
        tst.incrementWeight(word);
        // Save periodically or on boost to ensure persistence
    }

    private void seedInitialData() {
        tst.insert("apple", 100, "/result");
        tst.insert("apply", 90, "/result");
        tst.insert("application", 85, "/result");
        tst.insert("appetizer", 70, "/result");
        tst.insert("banana", 50, "/result");
        tst.insert("ball", 60, "/result");
        tst.insert("battery", 40, "/result");
    }

    // Now returns List<SearchResult> to match the TST and Frontend
    public List<SearchResult> getSuggestions(String query) {
        return tst.autocomplete(query, 5);
    }

    public List<SearchResult> getFuzzySuggestions(String query) {
        return tst.fuzzySearch(query, 1, 5);
    }

    // Helper record for CSV export
    public static record TstEntry(int weight, String url) {}
}
