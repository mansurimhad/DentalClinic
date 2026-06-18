package com.dentalclinic.dao;

import com.dentalclinic.models.User;
import com.dentalclinic.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class UserDAO {

    public boolean registerUser(User user) {
        String sql = "INSERT INTO Users (FullName, Email, PasswordHash, BirthDate, Role) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setDate(4, java.sql.Date.valueOf(user.getBirthDate()));
            stmt.setString(5, user.getRole());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public User login(String email, String password) {
        String sql = "SELECT * FROM Users WHERE Email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String hash = rs.getString("PasswordHash");

                if (org.mindrot.jbcrypt.BCrypt.checkpw(password, hash)) {
                    boolean blocked = rs.getBoolean("IsBlocked");

                    User user = new User();
                    user.setUserID(rs.getInt("UserID"));
                    user.setFullName(rs.getString("FullName"));
                    user.setEmail(rs.getString("Email"));
                    user.setPasswordHash(hash);
                    user.setBirthDate(rs.getDate("BirthDate").toLocalDate());
                    user.setRole(rs.getString("Role"));
                    user.setBlocked(blocked);

                    return user;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}