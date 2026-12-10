package smartbite;

import java.sql.*;

public class UserDAO {

    // returns User if credentials match, else null
    public User login(String username, String password) {
        String sql = "SELECT user_id, username FROM users WHERE username = ? AND password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new User(rs.getInt("user_id"), rs.getString("username"));
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("DB error during login", e);
        }
    }

    public User register(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            return new User(keys.getInt(1), username);
        } catch (SQLException e) {
            throw new RuntimeException("Username already taken or DB error", e);
        }
    }
}
