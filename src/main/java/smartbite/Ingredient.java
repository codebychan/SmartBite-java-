package smartbite;

// Simple model class - demonstrates ENCAPSULATION
public class Ingredient {
    private int id;
    private String name;

    public Ingredient(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() { return name; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Ingredient)) return false;
        return name.equalsIgnoreCase(((Ingredient) o).name);
    }

    @Override
    public int hashCode() { return name.toLowerCase().hashCode(); }
}
