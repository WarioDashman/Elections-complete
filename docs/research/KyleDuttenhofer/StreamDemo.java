import java.util.*;
import java.util.stream.*;

public class StreamDemo {

    public static void main(String[] args) {

        List<Integer> lijst = new ArrayList<>();

        Random random = new Random();

        // Testdata genereren
        for (int i = 0; i < 10_000_000; i++) {
            lijst.add(random.nextInt(1000));
        }

        // Traditionele loop

        long startLoop = System.currentTimeMillis();

        List<Integer> resultLoop = new ArrayList<>();

        for (Integer getal : lijst) {
            if (getal % 2 == 0) {
                resultLoop.add(getal * 2);
            }
        }

        long endLoop = System.currentTimeMillis();

        System.out.println("Loop tijd: " + (endLoop - startLoop) + " ms");

        // Stream

        long startStream = System.currentTimeMillis();

        List<Integer> resultStream = lijst.stream()
                .filter(getal -> getal % 2 == 0)
                .map(getal -> getal * 2)
                .toList();

        long endStream = System.currentTimeMillis();

        System.out.println("Stream tijd: " + (endStream - startStream) + " ms");

        // Parallel Stream

        long startParallel = System.currentTimeMillis();

        List<Integer> resultParallel = lijst.parallelStream()
                .filter(getal -> getal % 2 == 0)
                .map(getal -> getal * 2)
                .toList();

        long endParallel = System.currentTimeMillis();

        System.out.println("Parallel Stream tijd: " + (endParallel - startParallel) + " ms");
    }
}
