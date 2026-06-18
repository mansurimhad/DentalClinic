package com.dentalclinic.dao;
import com.dentalclinic.models.ReviewItem;
import com.dentalclinic.models.Category;
import com.dentalclinic.models.Doctor;
import com.dentalclinic.models.ServiceItem;
import com.dentalclinic.utils.DatabaseConnection;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.dentalclinic.models.AppointmentItem;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;
import com.dentalclinic.models.AdminAppointmentItem;
import com.dentalclinic.models.DoctorRatingItem;
import java.sql.ResultSet;
import java.sql.Connection;
public class ClinicDAO {
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM Categories";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("CategoryID"), rs.getString("CategoryName")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public double getAverageRating(int serviceId) {
        String sql = "SELECT AVG(Rating) FROM Reviews WHERE ServiceId = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, serviceId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return 0.0;
    }
    public List<ReviewItem> getReviewsByService(int serviceId) {
        List<ReviewItem> list = new ArrayList<>();
        String sql = "SELECT u.FullName, r.Rating, r.Comment, r.ReviewDate " +
                "FROM Reviews r " +
                "JOIN Users u ON r.UserID = u.UserID " +
                "WHERE r.ServiceID = ? " +
                "ORDER BY r.ReviewDate DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, serviceId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Timestamp ts = rs.getTimestamp("ReviewDate");
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy в HH:mm:ss");
                    String dateStr = (ts != null) ? sdf.format(ts) : "";
                    list.add(new ReviewItem(
                            rs.getString("FullName"),
                            rs.getInt("Rating"),
                            rs.getString("Comment"),
                            dateStr
                    ));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    public List<AdminAppointmentItem> getAllAppointmentsForAdmin() {
        List<AdminAppointmentItem> list = new ArrayList<>();
        String sql = "SELECT a.AppointmentID, u.FullName AS PatientName, s.ServiceName, a.AppointmentDate, a.Status " +
                "FROM Appointments a " +
                "JOIN Users u ON a.UserID = u.UserID " +
                "JOIN Services s ON a.ServiceID = s.ServiceID " +
                "ORDER BY a.AppointmentDate DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                java.sql.Timestamp timestamp = rs.getTimestamp("AppointmentDate");
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy в HH:mm");
                list.add(new AdminAppointmentItem(
                        rs.getInt("AppointmentID"),
                        rs.getString("PatientName"),
                        rs.getString("ServiceName"),
                        sdf.format(timestamp),
                        rs.getString("Status")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    public boolean updateStatusById(int appointmentId, String newStatus) {
        String sql = "UPDATE Appointments SET Status = ? WHERE AppointmentID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, appointmentId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public List<DoctorRatingItem> getDoctorRatingsFromView() {
        List<DoctorRatingItem> list = new ArrayList<>();
        String sql = "SELECT * FROM DoctorRating ORDER BY Rating DESC NULLS LAST";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new DoctorRatingItem(
                        rs.getInt("DoctorID"),
                        rs.getString("FullName"),
                        rs.getBigDecimal("Rating") != null ? rs.getBigDecimal("Rating").doubleValue() : 0.0
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    public boolean addService(String name, String desc, double price, int categoryId, int doctorId) {
        String sql = "INSERT INTO Services (ServiceName, Description, Price, CategoryID, DoctorID) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, desc);
            stmt.setBigDecimal(3, java.math.BigDecimal.valueOf(price));
            stmt.setInt(4, categoryId);
            stmt.setInt(5, doctorId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public boolean updateService(int serviceId, String name, String desc, double price, int categoryId, int doctorId) {
        String sql = "UPDATE Services SET ServiceName = ?, Description = ?, Price = ?, CategoryID = ?, DoctorID = ? WHERE ServiceID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, desc);
            stmt.setBigDecimal(3, java.math.BigDecimal.valueOf(price));
            stmt.setInt(4, categoryId);
            stmt.setInt(5, doctorId);
            stmt.setInt(6, serviceId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public boolean deleteService(int serviceId) {
        String sql = "DELETE FROM Services WHERE ServiceID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, serviceId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public List<Doctor> getAllDoctors() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT DoctorID, FullName, Specialization, ExperienceYears FROM Doctors";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Doctor(
                        rs.getInt("DoctorID"),
                        rs.getString("FullName"),
                        rs.getString("Specialization"),
                        rs.getInt("ExperienceYears")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public boolean addCategory(String categoryName) {
        String sql = "INSERT INTO Categories (CategoryName) VALUES (?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categoryName);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public boolean updateCategory(int categoryId, String newName) {
        String sql = "UPDATE Categories SET CategoryName = ? WHERE CategoryID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newName);
            stmt.setInt(2, categoryId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public boolean deleteCategory(int categoryId) {
        String sql = "DELETE FROM Categories WHERE CategoryID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public void updateAppointmentStatus(int userId, int serviceId, String newStatus) {
        String sql = "UPDATE Appointments SET Status = ? WHERE UserID = ? AND ServiceID = ? AND Status = 'Pending'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, userId);
            stmt.setInt(3, serviceId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public boolean addDoctor(String fullName, String specialization, int experience) {
        String sql = "INSERT INTO Doctors (FullName, Specialization, Experience) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, fullName);
            stmt.setString(2, specialization);
            stmt.setInt(3, experience);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public boolean updateDoctor(int doctorId, String fullName, String specialization, int experience) {
        String sql = "UPDATE Doctors SET FullName = ?, Specialization = ?, Experience = ? WHERE DoctorID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, fullName);
            stmt.setString(2, specialization);
            stmt.setInt(3, experience);
            stmt.setInt(4, doctorId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteDoctor(int doctorId) {
        String sql = "DELETE FROM Doctors WHERE DoctorID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, doctorId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
    public List<ServiceItem> getAllServices() {
        List<ServiceItem> list = new ArrayList<>();
        String sql = "SELECT s.ServiceID, s.ServiceName, s.Description, s.Price, c.CategoryName, d.FullName AS DoctorName, " +
                "s.ImageName, " +
                "COALESCE(AVG(r.Rating), 0.0) AS AvgRating, " +
                "COUNT(r.ReviewID) AS ReviewsCount " +
                "FROM Services s " +
                "JOIN Categories c ON s.CategoryID = c.CategoryID " +
                "JOIN Doctors d ON s.DoctorID = d.DoctorID " +
                "LEFT JOIN Reviews r ON s.ServiceID = r.ServiceID " +
                "GROUP BY s.ServiceID, s.ServiceName, s.Description, s.Price, c.CategoryName, d.FullName, s.ImageName " +
                "ORDER BY s.ServiceID";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String imgName = rs.getString("ImageName");
                if (imgName == null || imgName.trim().isEmpty()) {
                    imgName = "default.png";
                }
                list.add(new ServiceItem(
                        rs.getInt("ServiceID"),
                        rs.getString("ServiceName"),
                        rs.getString("Description"),
                        rs.getBigDecimal("Price").doubleValue(),
                        rs.getString("CategoryName"),
                        rs.getString("DoctorName"),
                        rs.getBigDecimal("AvgRating").doubleValue(),
                        rs.getInt("ReviewsCount"),
                        imgName
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public List<com.dentalclinic.models.User> getAllUsers() {
        List<com.dentalclinic.models.User> list = new ArrayList<>();
        String sql = "SELECT UserID, FullName, Email, BirthDate, Role, IsBlocked FROM Users WHERE Role != 'Admin' ORDER BY UserID";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                com.dentalclinic.models.User user = new com.dentalclinic.models.User();
                user.setUserID(rs.getInt("UserID"));
                user.setFullName(rs.getString("FullName"));
                user.setEmail(rs.getString("Email"));
                user.setBirthDate(rs.getDate("BirthDate").toLocalDate());
                user.setRole(rs.getString("Role"));
                user.setBlocked(rs.getBoolean("IsBlocked"));
                list.add(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public boolean toggleUserBlockStatus(int userId, boolean shouldBlock) {
        String sql = "UPDATE Users SET IsBlocked = ? WHERE UserID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, shouldBlock);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<AppointmentItem> getUserAppointments(int userId) {
        List<AppointmentItem> list = new ArrayList<>();
        String sql = "SELECT a.AppointmentDate, s.ServiceID, s.ServiceName, d.FullName AS DoctorName, a.Status " +
                "FROM Appointments a " +
                "JOIN Services s ON a.ServiceID = s.ServiceID " +
                "JOIN Doctors d ON s.DoctorID = d.DoctorID " +
                "WHERE a.UserID = ? " +
                "ORDER BY a.AppointmentDate DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Timestamp timestamp = rs.getTimestamp("AppointmentDate");
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy в HH:mm");
                    String formattedDate = sdf.format(timestamp);
                    String dbStatus = rs.getString("Status");
                    String displayStatus = dbStatus;
                    if ("Pending".equalsIgnoreCase(dbStatus)) displayStatus = "Ожидание";
                    else if ("Completed".equalsIgnoreCase(dbStatus)) displayStatus = "Завершен";
                    else if ("Cancelled".equalsIgnoreCase(dbStatus)) displayStatus = "Отменен";
                    list.add(new AppointmentItem(
                            rs.getInt("ServiceID"),
                            formattedDate,
                            rs.getString("ServiceName"),
                            rs.getString("DoctorName"),
                            displayStatus
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public boolean saveReview(int userId, int serviceId, int rating, String comment) {
        String sql = "INSERT INTO Reviews (UserID, ServiceID, Rating, Comment) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, serviceId);
            stmt.setInt(3, rating);
            stmt.setString(4, comment);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean bookAppointment(int userId, int serviceId, LocalDateTime dateTime) {
        String checkSql = "SELECT COUNT(*) FROM Appointments WHERE UserID = ? AND ServiceID = ? AND Status = 'Pending'";
        String insertSql = "INSERT INTO Appointments (UserID, ServiceID, AppointmentDate, Status) VALUES (?, ?, ?, 'Pending')";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, userId);
                checkStmt.setInt(2, serviceId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        System.out.println("Пользователь уже записан на эту услугу!");
                        return false;
                    }
                }
            }
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, serviceId);
                insertStmt.setTimestamp(3, Timestamp.valueOf(dateTime));
                return insertStmt.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}