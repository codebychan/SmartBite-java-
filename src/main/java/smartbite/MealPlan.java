package smartbite;

public class MealPlan {
    private int id;
    private String day;
    private String mealType;
    private String recipeName;

    public MealPlan(int id, String day, String mealType, String recipeName) {
        this.id = id;
        this.day = day;
        this.mealType = mealType;
        this.recipeName = recipeName;
    }

    public int getId() { return id; }
    public String getDay() { return day; }
    public String getMealType() { return mealType; }
    public String getRecipeName() { return recipeName; }

    @Override
    public String toString() {
        return day + " - " + mealType + " : " + recipeName;
    }
}
