package smartbite;

import java.util.List;

public class NonVegRecipe extends Recipe {
    public NonVegRecipe(int id, String name, List<String> ingredients, boolean highProtein, boolean highFat, String instructions) {
        super(id, name, ingredients, highProtein, highFat, instructions);
    }

    @Override
    public String getCategory() { return "Non-Veg"; } // POLYMORPHISM - method overriding
}
