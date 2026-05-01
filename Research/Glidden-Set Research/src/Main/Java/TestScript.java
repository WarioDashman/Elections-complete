package set;

import java.util.HashSet;
import java.util.TreeSet;

public class TestScript {
    public static void main(String[] args) {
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
    }

}

