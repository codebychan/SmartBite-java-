package smartbite;

import java.util.List;

// ABSTRACT CLASS - demonstrates ABSTRACTION + base for INHERITANCE
public abstract class Recipe implements Displayable {
    private int id;
    private String name;
    private List<String> ingredients;
    private boolean highProtein;
    private boolean highFat;
    private String instructions;

    public Recipe(int id, String name, List<String> ingredients, boolean highProtein, boolean highFat, String instructions) {
        this.id = id;
        this.name = name;
        this.ingredients = ingredients;
        this.highProtein = highProtein;
        this.highFat = highFat;
        this.instructions = instructions;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public List<String> getIngredients() { return ingredients; }
    public boolean isHighProtein() { return highProtein; }
    public boolean isHighFat() { return highFat; }
    public String getInstructions() { return instructions; }

    // abstract method -> overridden differently by subclasses (POLYMORPHISM)
    public abstract String getCategory();

    // Counts how many required ingredients are NOT in the user's list
    public List<String> findMissing(List<String> userIngredients) {
        return ingredients.stream()
                .filter(req -> userIngredients.stream().noneMatch(u -> u.equalsIgnoreCase(req)))
                .toList();
    }

    @Override
    public String display() {
        String tags = (highProtein ? " [High Protein]" : "") + (highFat ? " [High Fat]" : "");
        return name + " (" + getCategory() + ")" + tags;
    }
}
