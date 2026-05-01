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

        System.out.println(setCategories.getCategories());

        SetCategories hashSetCategories = new SetCategories(new HashSet<>());
        SetCategories treeSetCategories = new SetCategories(new TreeSet<>());
    }

}

