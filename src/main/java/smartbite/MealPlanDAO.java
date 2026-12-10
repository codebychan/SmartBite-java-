package smartbite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MealPlanDAO {

    public void addPlan(int userId, String day, String mealType, int recipeId) {
        String sql = "INSERT INTO meal_plan (user_id, day_of_week, meal_type, recipe_id) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, day);
            ps.setString(3, mealType);
            ps.setInt(4, recipeId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB error while saving meal plan", e);
        }
    }

    public void removePlan(int planId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM meal_plan WHERE plan_id = ?")) {
            ps.setInt(1, planId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB error while removing meal plan entry", e);
        }
    }

    public List<MealPlan> getPlansForUser(int userId) {
        List<MealPlan> list = new ArrayList<>();
        String sql = "SELECT mp.plan_id, mp.day_of_week, mp.meal_type, r.name FROM meal_plan mp " +
                     "JOIN recipes r ON mp.recipe_id = r.recipe_id WHERE mp.user_id = ? " +
                     "ORDER BY FIELD(day_of_week,'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new MealPlan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB error while fetching meal plan", e);
        }
        return list;
    }
}
