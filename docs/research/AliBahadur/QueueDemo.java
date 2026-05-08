import java.util.*;

public class QueueDemo {

    public static void main(String[] args) {
        int[] sizes = {100_000, 1_000_000, 10_000_000};

        for (int size : sizes) {
            System.out.println("\n==============================");
            System.out.println("Test with " + size + " elements");
            System.out.println("==============================");

            List<Integer> data = generateData(size);

            warmup(data);

            double avgLinkedOffer  = averageOfferTest(new LinkedList<>(), data);
            double avgDequeOffer   = averageOfferTest(new ArrayDeque<>(), data);

            double avgLinkedPoll   = averagePollTest(new LinkedList<>(), data);
            double avgDequePoll    = averagePollTest(new ArrayDeque<>(), data);

            double avgLinkedPeek   = averagePeekTest(new LinkedList<>(), data);
            double avgDequePeek    = averagePeekTest(new ArrayDeque<>(), data);

            System.out.printf("Avg LinkedList offer: %.2f ms%n",  avgLinkedOffer);
            System.out.printf("Avg ArrayDeque offer: %.2f ms%n",  avgDequeOffer);
            System.out.printf("Avg LinkedList poll:  %.2f ms%n",  avgLinkedPoll);
            System.out.printf("Avg ArrayDeque poll:  %.2f ms%n",  avgDequePoll);
            System.out.printf("Avg LinkedList peek:  %.2f ms%n",  avgLinkedPeek);
            System.out.printf("Avg ArrayDeque peek:  %.2f ms%n",  avgDequePeek);
        }
    }

    public static List<Integer> generateData(int size) {
        List<Integer> list = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            list.add(random.nextInt(10_000));
        }
        return list;
    }

    public static void warmup(List<Integer> data) {
        for (int i = 0; i < 3; i++) {
            Queue<Integer> ll = new LinkedList<>(data);
            Queue<Integer> ad = new ArrayDeque<>(data);
            while (!ll.isEmpty()) ll.poll();
            while (!ad.isEmpty()) ad.poll();
        }
    }

    public static double averageOfferTest(Queue<Integer> queue, List<Integer> data) {
        double total = 0;
        for (int i = 0; i < 5; i++) {
            queue.clear();
            long start = System.nanoTime();
            for (int val : data) queue.offer(val);
            total += (System.nanoTime() - start) / 1_000_000.0;
        }
        return total / 5;
    }

    public static double averagePollTest(Queue<Integer> queue, List<Integer> data) {
        double total = 0;
        for (int i = 0; i < 5; i++) {
            queue.addAll(data);
            long start = System.nanoTime();
            while (!queue.isEmpty()) queue.poll();
            total += (System.nanoTime() - start) / 1_000_000.0;
        }
        return total / 5;
    }

    public static double averagePeekTest(Queue<Integer> queue, List<Integer> data) {
        queue.addAll(data);
        double total = 0;
        for (int i = 0; i < 5; i++) {
            long start = System.nanoTime();
            for (int j = 0; j < data.size(); j++) queue.peek();
            total += (System.nanoTime() - start) / 1_000_000.0;
        }
        return total / 5;
    }
}