import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class ListPerformanceTest {

    public static void main(String[] args) {

        // Create lists
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        // Add 100000 elements
        for (int i = 0; i < 100000; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }

        // -------------------------------
        // ACCESS TIME TEST
        // -------------------------------

        long startArrayAccess = System.nanoTime();

        for (int i = 0; i < 100000; i++) {
            arrayList.get(i);
        }

        long endArrayAccess = System.nanoTime();

        long startLinkedAccess = System.nanoTime();

        for (int i = 0; i < 100000; i++) {
            linkedList.get(i);
        }

        long endLinkedAccess = System.nanoTime();

        // -------------------------------
        // INSERT + DELETE TEST
        // -------------------------------

        long startArrayModify = System.nanoTime();

        for (int i = 0; i < 100000; i++) {
            arrayList.add(500, i);
            arrayList.remove(500);
        }

        long endArrayModify = System.nanoTime();

        long startLinkedModify = System.nanoTime();

        for (int i = 0; i < 100000; i++) {
            linkedList.add(500, i);
            linkedList.remove(500);
        }

        long endLinkedModify = System.nanoTime();

        // Convert to milliseconds
        double arrayAccessMs = (endArrayAccess - startArrayAccess) / 1_000_000.0;
        double linkedAccessMs = (endLinkedAccess - startLinkedAccess) / 1_000_000.0;

        double arrayModifyMs = (endArrayModify - startArrayModify) / 1_000_000.0;
        double linkedModifyMs = (endLinkedModify - startLinkedModify) / 1_000_000.0;

        // Print results
        System.out.println("=== ACCESS TIME TEST ===");
        System.out.println("ArrayList access time: " + arrayAccessMs + " ms");
        System.out.println("LinkedList access time: " + linkedAccessMs + " ms");

        System.out.println();

        System.out.println("=== INSERT / DELETE TEST ===");
        System.out.println("ArrayList insert/delete time: " + arrayModifyMs + " ms");
        System.out.println("LinkedList insert/delete time: " + linkedModifyMs + " ms");
    }
}