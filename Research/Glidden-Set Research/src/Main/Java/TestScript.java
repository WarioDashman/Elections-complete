package set;

import java.util.HashSet;
import java.util.TreeSet;

public class TestScript {
    public static void main(String[] args) {
        // ===== 1. Klein voorbeeld: verschil in volgorde =====
        SetCategories setCategories = new SetCategories();
        setCategories.addCategory("Fastfood");
        setCategories.addCategory("Italian");
        setCategories.addCategory("Asian");
        setCategories.addCategory("Vietnamese");
        setCategories.addCategory("Spanish");

        System.out.println("Default (HashSet) categories: " + setCategories.getCategories());

        SetCategories hashSetCategories = new SetCategories(new HashSet<>());
        SetCategories treeSetCategories = new SetCategories(new TreeSet<>());

        hashSetCategories.addCategory("Fastfood");
        hashSetCategories.addCategory("Italian");
        hashSetCategories.addCategory("Asian");
        hashSetCategories.addCategory("Vietnamese");
        hashSetCategories.addCategory("Spanish");

        treeSetCategories.addCategory("Fastfood");
        treeSetCategories.addCategory("Italian");
        treeSetCategories.addCategory("Asian");
        treeSetCategories.addCategory("Vietnamese");
        treeSetCategories.addCategory("Spanish");

        System.out.println("HashSetCategories: " + hashSetCategories.getCategories());
        System.out.println("TreeSetCategories: " + treeSetCategories.getCategories());

        // ===== 2. Benchmark: HashSet vs TreeSet =====

        int n = 100000; // test number of elements

        java.util.HashSet<Integer> hashSet = new java.util.HashSet<>();
        java.util.TreeSet<Integer> treeSet = new java.util.TreeSet<>();

        long startAddHashSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            hashSet.add(i);
        }
        long endAddHashSet = System.nanoTime();

        long startAddTreeSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            treeSet.add(i);
        }
        long endAddTreeSet = System.nanoTime();

        long startContainHashSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            hashSet.contains(i);
        }
        long endContainHashSet = System.nanoTime();

        long startContainTreeSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            treeSet.contains(i);
        }
        long endContainTreeSet = System.nanoTime();

        long startRemoveHashSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            hashSet.remove(i);
        }
        long endRemoveHashSet = System.nanoTime();

        long startRemoveTreeSet = System.nanoTime();
        for (int i = 0; i < n; i++) {
            treeSet.remove(i);
        }
        long endRemoveTreeSet = System.nanoTime();

        // results inmilliseconds
        System.out.println("\n===== Benchmark results (n = " + n + ") =====");
        System.out.println("Add   HashSet : " + (endAddHashSet - startAddHashSet) / 1_000_000.0 + " ms");
        System.out.println("Add   TreeSet : " + (endAddTreeSet - startAddTreeSet) / 1_000_000.0 + " ms");
        System.out.println("Find  HashSet : " + (endContainHashSet - startContainHashSet) / 1_000_000.0 + " ms");
        System.out.println("Find  TreeSet : " + (endContainTreeSet - startContainTreeSet) / 1_000_000.0 + " ms");
        System.out.println("Remove HashSet: " + (endRemoveHashSet - startRemoveHashSet) / 1_000_000.0 + " ms");
        System.out.println("Remove TreeSet: " + (endRemoveTreeSet - startRemoveTreeSet) / 1_000_000.0 + " ms");


    }

}

