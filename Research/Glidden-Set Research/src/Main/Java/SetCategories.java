package set:

import java.util.HashSet;
import java.util.Set;

public class SetCategories {
    private Set<String> categories;

    public SetCategories(Set<String> categories) {
        this.categories = categories;
    }

    public void addCategory(String category) {
        categories.add(category);
    }

    public Set<String> getCategories() {
        return categories;
    }
}