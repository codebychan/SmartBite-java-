package smartbite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredientDAO {

    // ADD a suggested ingredient (picked from dropdown, so it always exists) for this user
    public void addIngredient(int userId, String name) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement find = con.prepareStatement(
                    "SELECT ingredient_id FROM ingredients WHERE name = ?");
            find.setString(1, name.trim().toLowerCase());
            ResultSet rs = find.executeQuery();
            if (!rs.next()) return; // should not happen since values come from suggestions
            int ingId = rs.getInt(1);

            PreparedStatement check = con.prepareStatement(
                    "SELECT id FROM user_ingredients WHERE ingredient_id = ? AND user_id = ?");
            check.setInt(1, ingId);
            check.setInt(2, userId);
            if (check.executeQuery().next()) return; // already added

            PreparedStatement insert = con.prepareStatement(
                    "INSERT INTO user_ingredients (user_id, ingredient_id) VALUES (?, ?)");
            insert.setInt(1, userId);
            insert.setInt(2, ingId);
            insert.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB error while adding ingredient", e);
        }
    }

    public void removeIngredient(int userId, String name) {
        String sql = "DELETE ui FROM user_ingredients ui " +
                     "JOIN ingredients i ON ui.ingredient_id = i.ingredient_id " +
                     "WHERE i.name = ? AND ui.user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim().toLowerCase());
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB error while removing ingredient", e);
        }
    }

    public List<String> getUserIngredients(int userId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT i.name FROM user_ingredients ui " +
                     "JOIN ingredients i ON ui.ingredient_id = i.ingredient_id " +
                     "WHERE ui.user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getString(1));
        } catch (SQLException e) {
            throw new RuntimeException("DB error while fetching ingredients", e);
        }
        return list;
    }

    // Ingredients NOT yet added by the user -> used to populate the suggestion dropdown
    public List<String> getSuggestableIngredients(int userId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT name FROM ingredients WHERE ingredient_id NOT IN " +
                     "(SELECT ingredient_id FROM user_ingredients WHERE user_id = ?) ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getString(1));
        } catch (SQLException e) {
            throw new RuntimeException("DB error while fetching suggestions", e);
        }
        return list;
    }
}
