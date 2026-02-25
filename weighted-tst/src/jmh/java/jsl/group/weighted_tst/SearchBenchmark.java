package jsl.group.weighted_tst;


import java.util.concurrent.TimeUnit;
import java.util.*;

import org.openjdk.jmh.annotations.*; // All JMH annotations are here

// FIX: Use org.openjdk.jmh.annotations.Mode instead of JsonCreator
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Thread)
@Fork(1)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
public class SearchBenchmark {

    private ThreadSafeWeightedTST tst;
    private HashMap<String, Integer> map;
    private String query = "apple";

    @Setup
    public void setup() {
        tst = new ThreadSafeWeightedTST();
        map = new HashMap<>();

        // Seed 10,000 words
        for (int i = 0; i < 10000; i++) {
            String word = "word" + i;
            tst.insert(word, i, "/url/" + i);
            map.put(word, i);
        }
        tst.insert("apple", 100, "/url/apple");
        map.put("apple", 100);
    }

    @Benchmark
    public Object testTSTAutocomplete() {
        // Testing the prefix search logic
        return tst.autocomplete(query, 5);
    }

    @Benchmark
    public Object testHashMapPrefixSearch() {
        // HashMap doesn't support prefixes, so it must iterate EVERYTHING
        List<String> results = new ArrayList<>();
        for (String key : map.keySet()) {
            if (key.startsWith(query)) {
                results.add(key);
                if (results.size() >= 5) break;
            }
        }
        return results;
    }
}

