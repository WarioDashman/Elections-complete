import java.util.LinkedList;

public class LinkedMemory {
        public static void main(String[] args) {
        LinkedList<Integer> linkedList = new LinkedList<>();
        for (int i = 0; i < 100; i++) {
            linkedList.add(i);
        }
        System.out.println("LinkedList size: " + linkedList.size());
    }
}
