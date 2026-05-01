package set;

public class TestScript {
    public static void main(String[] args) {
        SetCategories setCategories = new SetCategories();
        setCategories.addCategory("Fastfood");
        setCategories.addCategory("Italian");
        setCategories.addCategory("Asian");
        setCategories.addCategory("Vietnamese");
        setCategories.addCategory("Spanish");

        System.out.println(setCategories.getCategories());
    }

    }

