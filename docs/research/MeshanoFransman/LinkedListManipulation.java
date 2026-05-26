import java.util.LinkedList;

public class LinkedListManipulation {
        public static void main(String[] args) {
        LinkedList<String> linkedList = new LinkedList<>();
        linkedList.add("Meshano");
        linkedList.add("Ali");
        linkedList.add("Kyle");
        linkedList.add("Glidden");
        linkedList.add("Monsif");
        linkedList.remove(1);
        System.out.println(linkedList);
    }
}
