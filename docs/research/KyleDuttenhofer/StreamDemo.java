import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StreamDemo {

    public static void main(String[] args) {

        // Verschillende datasetgroottes
        int[] sizes = {100_000, 1_000_000, 10_000_000};

        for (int size : sizes) {

            System.out.println("\n==============================");
            System.out.println("Test met " + size + " elementen");
            System.out.println("==============================");

            List<Integer> lijst = generateData(size);

            warmup(lijst);

            double avgLoop = averageLoopTest(lijst);
            double avgStream = averageStreamTest(lijst);
            double avgParallel = averageParallelTest(lijst);

            System.out.printf("Gemiddelde Loop tijd: %.2f ms%n", avgLoop);
            System.out.printf("Gemiddelde Stream tijd: %.2f ms%n", avgStream);
            System.out.printf("Gemiddelde Parallel Stream tijd: %.2f ms%n", avgParallel);
        }
    }

    public static List<Integer> generateData(int size) {

        List<Integer> lijst = new ArrayList<>();

        Random random = new Random();

        for (int i = 0; i < size; i++) {
            lijst.add(random.nextInt(1000));
        }

        return lijst;
    }

    // JVM Warmup

    public static void warmup(List<Integer> lijst) {

        for (int i = 0; i < 3; i++) {

            List<Integer> loopResult = new ArrayList<>();

            for (Integer getal : lijst) {
                if (getal % 2 == 0) {
                    loopResult.add(getal * 2);
                }
            }

            lijst.stream()
                    .filter(getal -> getal % 2 == 0)
                    .map(getal -> getal * 2)
                    .toList();

            lijst.parallelStream()
                    .filter(getal -> getal % 2 == 0)
                    .map(getal -> getal * 2)
                    .toList();
        }
    }

    // Traditionele Loop

    public static double averageLoopTest(List<Integer> lijst) {

        double total = 0;

        for (int i = 0; i < 5; i++) {

            long start = System.nanoTime();

            List<Integer> result = new ArrayList<>();

            for (Integer getal : lijst) {
                if (getal % 2 == 0) {
                    result.add(getal * 2);
                }
            }

            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }

    // Stream

    public static double averageStreamTest(List<Integer> lijst) {

        double total = 0;

        for (int i = 0; i < 5; i++) {

            long start = System.nanoTime();

            List<Integer> result = lijst.stream()
                    .filter(getal -> getal % 2 == 0)
                    .map(getal -> getal * 2)
                    .toList();

            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }

    // Parallel Stream

    public static double averageParallelTest(List<Integer> lijst) {

        double total = 0;

        for (int i = 0; i < 5; i++) {

            long start = System.nanoTime();

            List<Integer> result = lijst.parallelStream()
                    .filter(getal -> getal % 2 == 0)
                    .map(getal -> getal * 2)
                    .toList();

            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }
}

