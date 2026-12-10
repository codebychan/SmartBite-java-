package smartbite;

// CUSTOM EXCEPTION - demonstrates exception handling concept from syllabus
public class IngredientNotFoundException extends Exception {
    public IngredientNotFoundException(String message) {
        super(message);
    }
}
