package jsl.group.weighted_tst;

import org.openjdk.jol.info.GraphLayout;
import org.openjdk.jol.vm.VM;

public class TSTMemoryProfiler {
    public static void main(String[] args) {
        // 1. Show JVM details (important for compressed Oops/Headers)
        System.out.println(VM.current().details());

        ThreadSafeWeightedTST tst = new ThreadSafeWeightedTST();

        System.out.println("Seeding 10,000 words...");
        for (int i = 0; i < 10000; i++) {
            // Using different lengths to simulate a real dictionary
            tst.insert("word" + i, i, "/products/item/" + i);
        }

        // 2. Perform the "Deep" trace
        GraphLayout layout = GraphLayout.parseInstance(tst);

        System.out.println("\n" + "=".repeat(40));
        System.out.println("   TST DEEP MEMORY ANALYSIS");
        System.out.println("=".repeat(40));

        // Total bytes
        long totalBytes = layout.totalSize();
        System.out.printf("Total Footprint:  %,d bytes (%.2f KB)%n",
                totalBytes, totalBytes / 1024.0);

        // Count of every node object
        System.out.printf("Total Objects:    %,d%n", layout.totalCount());

        System.out.println("-".repeat(40));

        // 3. Breakdown by Class (Where is the memory actually going?)
        // This shows if URLs or Node pointers are the biggest cost
        System.out.println(layout.toFootprint());
        System.out.println("=".repeat(40));
    }
}

