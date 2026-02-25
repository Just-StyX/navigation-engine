package jsl.group.weighted_tst;

import org.openjdk.jol.info.GraphLayout;
import org.openjdk.jol.vm.VM;

public class MemoryProfiler {
    public static void main(String[] args) {
        System.out.println(VM.current().details());

        ThreadSafeWeightedTST tst = new ThreadSafeWeightedTST();

        // Seed 10,000 words to match your benchmark
        for (int i = 0; i < 10000; i++) {
            tst.insert("word" + i, i, "/url/" + i);
        }

        // Calculate the total memory used by the TST and all its Nodes
        GraphLayout layout = GraphLayout.parseInstance(tst);

        System.out.println("======================================");
        System.out.println("TST MEMORY FOOTPRINT (10,000 WORDS)");
        System.out.println("Total Size: " + (layout.totalSize() / 1024) + " KB");
        System.out.println("Total Objects: " + layout.totalCount());
        System.out.println("======================================");

        // Optional: Show the top 5 largest internal objects
        // System.out.println(layout.toFootprint());
    }
}
