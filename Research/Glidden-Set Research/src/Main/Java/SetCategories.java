package set;

import java.util.HashSet;
import java.util.Set;

public class SetCategories {
    private Set<String> categories;

    public SetCategories() {
        this.categories = new HashSet<>();
    }

    public SetCategories(Set<String> set) {
        this.categories = set;
    }

    public void addCategory(String category) {
        this.categories.add(category);
    }

    public Set<String> getCategories() {
        return this.categories;
    }
}