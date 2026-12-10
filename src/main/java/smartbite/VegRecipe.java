package smartbite;

import java.util.List;

// INHERITANCE - extends Recipe
public class VegRecipe extends Recipe {
    public VegRecipe(int id, String name, List<String> ingredients, boolean highProtein, boolean highFat, String instructions) {
        super(id, name, ingredients, highProtein, highFat, instructions);
    }

    @Override
    public String getCategory() { return "Veg"; } // POLYMORPHISM - method overriding
}
