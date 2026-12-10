package smartbite;

import java.sql.*;
import java.util.*;

public class RecipeDAO {

    public List<Recipe> getAllRecipes() {
        List<Recipe> recipes = new ArrayList<>();
        String sql = "SELECT recipe_id, name, diet_type, is_high_protein, is_high_fat, instructions FROM recipes";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("recipe_id");
                String name = rs.getString("name");
                String diet = rs.getString("diet_type");
                boolean protein = rs.getBoolean("is_high_protein");
                boolean fat = rs.getBoolean("is_high_fat");
                String instructions = rs.getString("instructions");
                List<String> ingredients = getIngredientsForRecipe(con, id);

                Recipe r = diet.equals("VEG")
                        ? new VegRecipe(id, name, ingredients, protein, fat, instructions)
                        : new NonVegRecipe(id, name, ingredients, protein, fat, instructions);
                recipes.add(r);
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB error while fetching recipes", e);
        }
        return recipes;
    }

    private List<String> getIngredientsForRecipe(Connection con, int recipeId) throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT i.name FROM recipe_ingredients ri " +
                     "JOIN ingredients i ON ri.ingredient_id = i.ingredient_id " +
                     "WHERE ri.recipe_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, recipeId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) list.add(rs.getString(1));
        return list;
    }

    public List<Recipe> getMakeableRecipes(List<String> userIngredients) {
        List<Recipe> result = new ArrayList<>();
        for (Recipe r : getAllRecipes()) {
            if (r.findMissing(userIngredients).isEmpty()) result.add(r);
        }
        return result;
    }

    // Filter by dietary preference tag: VEG, NON_VEG, HIGH_PROTEIN, HIGH_FAT, ALL
    public List<Recipe> filterByPreference(String preference) {
        List<Recipe> result = new ArrayList<>();
        for (Recipe r : getAllRecipes()) {
            switch (preference) {
                case "VEG" -> { if (r instanceof VegRecipe) result.add(r); }
                case "NON_VEG" -> { if (r instanceof NonVegRecipe) result.add(r); }
                case "HIGH_PROTEIN" -> { if (r.isHighProtein()) result.add(r); }
                case "HIGH_FAT" -> { if (r.isHighFat()) result.add(r); }
                default -> result.add(r);
            }
        }
        return result;
    }
}
