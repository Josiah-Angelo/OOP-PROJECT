package com.example.userprototype.db;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataStore {

    public static class Student {
        public String id;
        public String name;
        public String course;
        public String email;
        public String mobile;
        public String password;
        public String luckyNumber;
        public String birthCity;
        public String childhoodNickname;
        public String profilePicture;
        public String createdAt;
        public boolean isDeleted;
        public boolean isLoggedIn;
        public Student(String id, String name) { this.id = id; this.name = name; }
    }

    public static class Admin {
        public String id;
        public String name;
        public String password;
        public String luckyNumber;
        public String birthCity;
        public String childhoodNickname;
        public String profilePicture;
        public String createdAt;
    }

    public static class Transaction {
        public int id;
        public String studentId;
        public int bottles;
        public double points;
        public String activityName;
        public String date;
        public String status;
        
        public int getId() { return id; }
        public String getStudentId() { return studentId; }
        public int getBottles() { return bottles; }
        public double getPoints() { return points; }
        public String getActivityName() { return activityName; }
        public String getDate() { return date; }
        public String getStatus() { return status; }
        
        public String getParsedActivityName() {
            if (activityName == null) return "Unknown";
            if (activityName.startsWith("Plastic Bottle")) return "Plastic Bottle Submission";
            if (activityName.startsWith("Redeemed")) return activityName.replace("Redeemed - ", "").replace("Redeemed ", "");
            return activityName;
        }
        
        public String getBottleType() {
            if (activityName != null && activityName.startsWith("Plastic Bottle / ")) {
                return activityName.replace("Plastic Bottle / ", "").trim();
            }
            return "-";
        }
        
        public String getRedeemedItem() {
            if (activityName != null && activityName.startsWith("Redeemed - ")) {
                 return activityName.replace("Redeemed - ", "").trim();
            }
            return "-";
        }

        public Transaction(int id, String studentId, int bottles, double points, String activityName, String date, String status) {
            this.id = id; this.studentId = studentId; this.bottles = bottles; this.points = points;
            this.activityName = activityName; this.date = date; this.status = status;
        }
        // Legacy constructor
        public Transaction(int id, String studentId, int bottles, double points, String activityName, String date) {
            this(id, studentId, bottles, points, activityName, date, "ACCEPTED");
        }
    }

    public static class Reward {
        public int id;
        public String name;
        public String category;
        public double pointsRequired;
        public String description;
        public int stock;
        public String stockStatus;
        public boolean isActive;
        public String imagePath;
        public boolean isArchived;
        
        public Reward(int id, String name, String category, double pointsRequired, String description, int stock, String stockStatus, boolean isActive, String imagePath, boolean isArchived) {
            this.id = id; this.name = name; this.category = category; this.pointsRequired = pointsRequired; 
            this.description = description; this.stock = stock; this.stockStatus = stockStatus; this.isActive = isActive; this.imagePath = imagePath; this.isArchived = isArchived;
        }
        public Reward(String name, String category, double pointsRequired, String description, int stock, String stockStatus, String imagePath) {
            this(-1, name, category, pointsRequired, description, stock, stockStatus, true, imagePath, false);
        }
    }

    public static class Notification {
        public int id;
        public String studentId;
        public String message;
        public boolean isRead;
        public String date;
        public Notification(int id, String studentId, String message, boolean isRead, String date) {
            this.id = id; this.studentId = studentId; this.message = message; this.isRead = isRead; this.date = date;
        }
    }

    private static final String DB_URL = "jdbc:sqlite:app.db";

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initialize() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            
            stmt.execute("CREATE TABLE IF NOT EXISTS students (id TEXT PRIMARY KEY, name TEXT)");
            try { stmt.execute("ALTER TABLE students ADD COLUMN course TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN email TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN mobile TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN password TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN lucky_number TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN birth_city TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN childhood_nickname TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN profile_picture TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN created_at TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN is_deleted INTEGER DEFAULT 0"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE students ADD COLUMN is_logged_in INTEGER DEFAULT 0"); } catch (Exception ignored) {}

            stmt.execute("CREATE TABLE IF NOT EXISTS admins (id TEXT PRIMARY KEY, name TEXT, password TEXT, lucky_number TEXT, birth_city TEXT, childhood_nickname TEXT)");
            try { stmt.execute("ALTER TABLE admins ADD COLUMN profile_picture TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE admins ADD COLUMN created_at TEXT"); } catch (Exception ignored) {}

            stmt.execute("CREATE TABLE IF NOT EXISTS transactions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "studentId TEXT, " +
                    "bottles INTEGER, " +
                    "points REAL, " +
                    "activityName TEXT, " +
                    "date TEXT, " +
                    "status TEXT DEFAULT 'ACCEPTED', " +
                    "FOREIGN KEY(studentId) REFERENCES students(id))");
            try { stmt.execute("ALTER TABLE transactions ADD COLUMN status TEXT DEFAULT 'ACCEPTED'"); } catch (Exception ignored) {}

            stmt.execute("CREATE TABLE IF NOT EXISTS rewards (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, " +
                    "category TEXT, " +
                    "pointsRequired REAL, " +
                    "description TEXT, " +
                    "stock INTEGER, " +
                    "stockStatus TEXT, " +
                    "is_active INTEGER DEFAULT 1, " +
                    "is_archived INTEGER DEFAULT 0)");
            try { stmt.execute("ALTER TABLE rewards ADD COLUMN is_active INTEGER DEFAULT 1"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE rewards ADD COLUMN image_path TEXT"); } catch (Exception ignored) {}
            try { stmt.execute("ALTER TABLE rewards ADD COLUMN is_archived INTEGER DEFAULT 0"); } catch (Exception ignored) {}

            stmt.execute("CREATE TABLE IF NOT EXISTS notifications (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "studentId TEXT, " +
                    "message TEXT, " +
                    "is_read INTEGER DEFAULT 0, " +
                    "date TEXT)");

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students");
            if (rs.next() && rs.getInt(1) == 0) {
                seedInitialData();
            }
            
            // Reset all login sessions on startup to prevent stuck active status after crash/close
            try { stmt.execute("UPDATE students SET is_logged_in = 0"); } catch (Exception ignored) {}

            // Seed Admin with requested credentials
            try {
                stmt.execute("INSERT OR IGNORE INTO admins (id, name, password, created_at) VALUES ('0502405', 'Admin', 'thisisadmin_123', '" + LocalDateTime.now().toString() + "')");
            } catch (Exception e) { e.printStackTrace(); }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void seedInitialData() {
        try (Connection conn = getConnection()) {
            String insertStudent = "INSERT OR IGNORE INTO students (id, name, course, email, mobile, password, created_at) VALUES (?, ?, 'N/A', 'N/A', ?, 'password123', ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertStudent)) {
                String[][] students = {
                    {"2024-00123", "Juan Dela Cruz", "09123456789"},
                    {"2024-00124", "Marie Santos", "09987654321"},
                    {"2024-00125", "Kyle Carlos", "09112223333"}
                };
                for (String[] s : students) {
                    pstmt.setString(1, s[0]);
                    pstmt.setString(2, s[1]);
                    pstmt.setString(3, s[2]);
                    pstmt.setString(4, LocalDateTime.now().minusDays(30).toString());
                    pstmt.executeUpdate();
                }
            }

            String insertReward = "INSERT INTO rewards (name, category, pointsRequired, description, stock, stockStatus, is_active) VALUES (?, ?, ?, ?, ?, ?, 1)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertReward)) {
                Object[][] rewards = {
                    {"School Supplies", "Supplies", 50.0, "Notebooks, pens, and other school essentials", 30, "MID"},
                    {"Snack Packs", "Food", 100.0, "Delicious snacks to enjoy anytime", 54, "HIGH"},
                    {"Eco Tumbler", "Merchandise", 150.0, "Stylish Tumbler for your daily hydration", 2, "LOW"},
                    {"Gift Certificate", "Supplies", 200.0, "Get a gift certificate from our partners", 10, "LOW"},
                    {"School Bag", "Merchandise", 300.0, "Durable bag for your daily school needs", 23, "MID"},
                    {"Wireless Earbuds", "Tech", 500.0, "High quality earbuds for your devices", 0, "NONE"}
                };
                for (Object[] r : rewards) {
                    pstmt.setString(1, (String) r[0]);
                    pstmt.setString(2, (String) r[1]);
                    pstmt.setDouble(3, (Double) r[2]);
                    pstmt.setString(4, (String) r[3]);
                    pstmt.setInt(5, (Integer) r[4]);
                    pstmt.setString(6, (String) r[5]);
                    pstmt.executeUpdate();
                }
            }

            // addTransaction automatically passes "ACCEPTED" status now if we use the right method
            addTransaction("2024-00123", 520, 260.0, "Plastic Bottle / Large", LocalDateTime.now().minusDays(5).toString());
            addTransaction("2024-00124", 450, 225.0, "Plastic Bottle / Small", LocalDateTime.now().minusDays(3).toString());
            addTransaction("2024-00125", 380, 190.0, "Plastic Bottle / Medium", LocalDateTime.now().minusDays(2).toString());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void addTransaction(String studentId, int bottles, double points, String activityName, String date) {
        addTransaction(studentId, bottles, points, activityName, date, "ACCEPTED");
    }

    public static void addTransaction(String studentId, int bottles, double points, String activityName, String date, String status) {
        String sql = "INSERT INTO transactions (studentId, bottles, points, activityName, date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            pstmt.setInt(2, bottles);
            pstmt.setDouble(3, points);
            pstmt.setString(4, activityName);
            pstmt.setString(5, date);
            pstmt.setString(6, status);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int getTotalBottlesRecycled() {
        String sql = "SELECT SUM(bottles) FROM transactions WHERE bottles > 0 AND status = 'ACCEPTED'";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {}
        return 0;
    }

    public static int getTotalActiveStudents() {
        String sql = "SELECT COUNT(*) FROM students WHERE is_deleted = 0 OR is_deleted IS NULL";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {}
        return 0;
    }

    public static int getStudentBottles(String studentId) {
        String sql = "SELECT SUM(bottles) FROM transactions WHERE studentId = ? AND bottles > 0 AND status = 'ACCEPTED'";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {}
        return 0;
    }

    public static double getStudentPoints(String studentId) {
        String sqlEarned = "SELECT SUM(points) FROM transactions WHERE studentId = ? AND points > 0 AND activityName NOT LIKE 'Redeemed%' AND status = 'ACCEPTED'";
        String sqlSpent = "SELECT SUM(points) FROM transactions WHERE studentId = ? AND activityName LIKE 'Redeemed%'";
        double earned = 0.0;
        double spent = 0.0;
        try (Connection conn = getConnection()) {
            try (PreparedStatement p1 = conn.prepareStatement(sqlEarned)) {
                p1.setString(1, studentId);
                ResultSet rs1 = p1.executeQuery();
                if (rs1.next()) earned = rs1.getDouble(1);
            }
            try (PreparedStatement p2 = conn.prepareStatement(sqlSpent)) {
                p2.setString(1, studentId);
                ResultSet rs2 = p2.executeQuery();
                if (rs2.next()) spent = rs2.getDouble(1); // Redemptions store negative points
            }
        } catch (SQLException e) {}
        return Math.max(0.0, earned + spent);
    }

    public static double getTotalPointsEarned() {
        String sql = "SELECT SUM(points) FROM transactions WHERE points > 0 AND activityName NOT LIKE 'Redeemed%' AND status = 'ACCEPTED'";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {}
        return 0.0;
    }

    public static int getTotalRewardsClaimed() {
        String sql = "SELECT COUNT(*) FROM transactions WHERE activityName LIKE 'Redeemed%'";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {}
        return 0;
    }

    public static void addTransaction(String studentId, int bottles, double points, String activityName) {
        addTransaction(studentId, bottles, points, activityName, LocalDateTime.now().toString());
    }
    
    public static List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY date DESC, id DESC";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Transaction(rs.getInt("id"), rs.getString("studentId"), rs.getInt("bottles"),
                    rs.getDouble("points"), rs.getString("activityName"), rs.getString("date"), rs.getString("status")));
            }
        } catch (SQLException e) {}
        return list;
    }
    
    public static List<Transaction> getTransactions(String studentId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE studentId = ? ORDER BY date DESC, id DESC";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(rs.getInt("id"), rs.getString("studentId"), rs.getInt("bottles"),
                    rs.getDouble("points"), rs.getString("activityName"), rs.getString("date"), rs.getString("status")));
            }
        } catch (SQLException e) {}
        return list;
    }

    public static List<Transaction> getTransactionsForReport(String studentId, String timeline, String reportType) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE 1=1";
        
        if (studentId != null && !studentId.isEmpty()) {
            sql += " AND studentId = '" + studentId.replace("'", "''") + "'";
        }
        
        LocalDateTime now = LocalDateTime.now();
        if ("Today".equalsIgnoreCase(timeline)) {
            sql += " AND date >= '" + now.toLocalDate().atStartOfDay().toString() + "'";
        } else if ("This Week".equalsIgnoreCase(timeline)) {
            sql += " AND date >= '" + now.minusDays(now.getDayOfWeek().getValue() - 1).toLocalDate().atStartOfDay().toString() + "'";
        } else if ("This Month".equalsIgnoreCase(timeline)) {
            sql += " AND date >= '" + now.withDayOfMonth(1).toLocalDate().atStartOfDay().toString() + "'";
        }

        if (reportType.toLowerCase().contains("bottle")) {
            sql += " AND bottles > 0 AND activityName NOT LIKE 'Redeemed%'";
        } else if (reportType.toLowerCase().contains("points")) {
            sql += " AND points > 0 AND activityName NOT LIKE 'Redeemed%'";
        } else if (reportType.toLowerCase().contains("redemption")) {
            sql += " AND activityName LIKE 'Redeemed%'";
        }

        sql += " ORDER BY date DESC, id DESC";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Transaction(rs.getInt("id"), rs.getString("studentId"), rs.getInt("bottles"),
                    rs.getDouble("points"), rs.getString("activityName"), rs.getString("date"), rs.getString("status")));
            }
        } catch (SQLException e) {}
        return list;
    }
    
    public static List<Reward> getRewards() {
        List<Reward> list = new ArrayList<>();
        String sql = "SELECT * FROM rewards";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                boolean isArchived = false;
                try { isArchived = rs.getInt("is_archived") == 1; } catch (Exception ignored) {}
                list.add(new Reward(rs.getInt("id"), rs.getString("name"), rs.getString("category"),
                    rs.getDouble("pointsRequired"), rs.getString("description"), rs.getInt("stock"), rs.getString("stockStatus"), rs.getInt("is_active") == 1, rs.getString("image_path"), isArchived));
            }
        } catch (SQLException e) {}
        return list;
    }
    
    public static void addReward(Reward r) {
        String sql = "INSERT INTO rewards (name, category, pointsRequired, description, stock, stockStatus, image_path) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, r.name); pstmt.setString(2, r.category); pstmt.setDouble(3, r.pointsRequired);
            pstmt.setString(4, r.description); pstmt.setInt(5, r.stock); pstmt.setString(6, r.stockStatus); pstmt.setString(7, r.imagePath);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }
    
    public static void updateReward(Reward r) {
        String sql = "UPDATE rewards SET name=?, category=?, pointsRequired=?, description=?, stock=?, stockStatus=?, image_path=?, is_active=? WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, r.name); pstmt.setString(2, r.category); pstmt.setDouble(3, r.pointsRequired);
            pstmt.setString(4, r.description); pstmt.setInt(5, r.stock); pstmt.setString(6, r.stockStatus); pstmt.setString(7, r.imagePath);
            pstmt.setInt(8, r.isActive ? 1 : 0);
            pstmt.setInt(9, r.id); pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void decrementRewardStock(String rewardName) {
        String sql = "UPDATE rewards SET stock = stock - 1 WHERE name = ? AND stock > 0";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, rewardName);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void deleteReward(int id) {
        String sql = "DELETE FROM rewards WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, id); pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void archiveReward(int id) {
        String sql = "UPDATE rewards SET is_archived=1 WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id); pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void unarchiveReward(int id) {
        String sql = "UPDATE rewards SET is_archived=0 WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id); pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void deleteStudent(String id) {
        String sql = "UPDATE students SET is_deleted=1 WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id); pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void hardDeleteStudent(String id) {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id); pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void reactivateStudent(String id) {
        String sql = "UPDATE students SET is_deleted=0 WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id); pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void setSessionValues(String course, String email, String mobile) {
        String id = SessionManager.getCurrentStudentId();
        if(id != null) {
            String sql = "UPDATE students SET course=?, email=?, mobile=? WHERE id=?";
            try(Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)){
                pstmt.setString(1, course);
                pstmt.setString(2, email);
                pstmt.setString(3, mobile);
                pstmt.setString(4, id);
                pstmt.executeUpdate();
            } catch(SQLException e){}
        }
    }

    public static void addNotification(String studentId, String message) {
        String sql = "INSERT INTO notifications (studentId, message, date) VALUES (?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            pstmt.setString(2, message);
            pstmt.setString(3, java.time.LocalDateTime.now().toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static List<Notification> getNotifications(String studentId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE studentId=? ORDER BY id DESC";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Notification(
                    rs.getInt("id"), rs.getString("studentId"),
                    rs.getString("message"), rs.getInt("is_read") == 1,
                    rs.getString("date")
                ));
            }
        } catch (SQLException e) {}
        return list;
    }

    public static int getUnreadNotificationsCount(String studentId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE studentId=? AND is_read=0";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {}
        return 0;
    }

    public static void markNotificationsAsRead(String studentId) {
        String sql = "UPDATE notifications SET is_read=1 WHERE studentId=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static List<Student> getStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Student s = new Student(rs.getString("id"), rs.getString("name"));
                try { s.course = rs.getString("course"); } catch (Exception ignored) {}
                try { s.email = rs.getString("email"); } catch (Exception ignored) {}
                try { s.mobile = rs.getString("mobile"); } catch (Exception ignored) {}
                try { s.profilePicture = rs.getString("profile_picture"); } catch (Exception ignored) {}
                try { s.isDeleted = rs.getInt("is_deleted") == 1; } catch (Exception ignored) {}
                try { s.isLoggedIn = rs.getInt("is_logged_in") == 1; } catch (Exception ignored) {}
                if (!s.isDeleted) {
                    list.add(s);
                }
            }
        } catch (SQLException e) {}
        return list;
    }
    
    public static List<Student> getAllStudentsIncludingDeleted() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Student s = new Student(rs.getString("id"), rs.getString("name"));
                try { s.course = rs.getString("course"); } catch (Exception ignored) {}
                try { s.email = rs.getString("email"); } catch (Exception ignored) {}
                try { s.mobile = rs.getString("mobile"); } catch (Exception ignored) {}
                try { s.profilePicture = rs.getString("profile_picture"); } catch (Exception ignored) {}
                try { s.isDeleted = rs.getInt("is_deleted") == 1; } catch (Exception ignored) {}
                try { s.isLoggedIn = rs.getInt("is_logged_in") == 1; } catch (Exception ignored) {}
                list.add(s);
            }
        } catch (SQLException e) {}
        return list;
    }
    
    public static Student getStudent(String id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Student s = new Student(rs.getString("id"), rs.getString("name"));
                s.password = rs.getString("password");
                s.course = rs.getString("course");
                s.email = rs.getString("email");
                s.mobile = rs.getString("mobile");
                s.createdAt = rs.getString("created_at");
                try { s.luckyNumber = rs.getString("lucky_number"); } catch (Exception ignored) {}
                try { s.birthCity = rs.getString("birth_city"); } catch (Exception ignored) {}
                try { s.childhoodNickname = rs.getString("childhood_nickname"); } catch (Exception ignored) {}
                try { s.profilePicture = rs.getString("profile_picture"); } catch (Exception ignored) {}
                try { s.isDeleted = rs.getInt("is_deleted") == 1; } catch (Exception ignored) {}
                try { s.isLoggedIn = rs.getInt("is_logged_in") == 1; } catch (Exception ignored) {}
                return s;
            }
        } catch (SQLException e) {}
        return null;
    }

    public static Student getStudentByIdAndPassword(String id, String password) {
        String sql = "SELECT * FROM students WHERE id = ? AND password = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Student s = new Student(rs.getString("id"), rs.getString("name"));
                try { s.profilePicture = rs.getString("profile_picture"); } catch (Exception ignored) {}
                try { s.isDeleted = rs.getInt("is_deleted") == 1; } catch (Exception ignored) {}
                return s;
            }
        } catch (SQLException e) {}
        return null;
    }

    public static boolean addStudent(String id, String name, String course, String email, String mobile, String password) {
        String sql = "INSERT INTO students (id, name, course, email, mobile, password, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.setString(2, name);
            pstmt.setString(3, course);
            pstmt.setString(4, email);
            pstmt.setString(5, mobile);
            pstmt.setString(6, password);
            pstmt.setString(7, java.time.LocalDateTime.now().toString());
            int affected = pstmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static void updateStudentLoginStatus(String studentId, boolean status) {
        String sql = "UPDATE students SET is_logged_in=? WHERE id=?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, status ? 1 : 0);
            pstmt.setString(2, studentId);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static Student getStudentByMobileAndPassword(String mobile, String password) {
        String sql = "SELECT * FROM students WHERE mobile = ? AND password = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, mobile);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Student s = new Student(rs.getString("id"), rs.getString("name"));
                try { s.profilePicture = rs.getString("profile_picture"); } catch (Exception ignored) {}
                try { s.isDeleted = rs.getInt("is_deleted") == 1; } catch (Exception ignored) {}
                return s;
            }
        } catch (SQLException e) {}
        return null;
    }

    public static Student getStudentByMobile(String mobile) {
        String query = "SELECT * FROM students WHERE mobile = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, mobile);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Student s = new Student(rs.getString("id"), rs.getString("name"));
                s.id = rs.getString("id");
                s.name = rs.getString("name");
                s.mobile = rs.getString("mobile");
                s.course = rs.getString("course");
                s.email = rs.getString("email");
                s.password = rs.getString("password");
                try { s.isDeleted = rs.getInt("is_deleted") == 1; } catch (Exception ignored) {}
                return s;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public static boolean checkAdminLogin(String mobile, String pwd) {
        String sql = "SELECT * FROM admins WHERE id = ? AND password = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, mobile);
            pstmt.setString(2, pwd);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) { return false; }
    }

    public static Admin getAdmin(String id) {
        String sql = "SELECT * FROM admins WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Admin a = new Admin();
                a.id = rs.getString("id");
                a.name = rs.getString("name");
                a.createdAt = rs.getString("created_at");
                a.password = rs.getString("password");
                a.luckyNumber = rs.getString("lucky_number");
                a.birthCity = rs.getString("birth_city");
                a.childhoodNickname = rs.getString("childhood_nickname");
                return a;
            }
        } catch (SQLException e) {}
        return null;
    }

    public static void setAdminSecurityQuestions(String id, String lucky, String city, String nick) {
        String sql = "UPDATE admins SET lucky_number = ?, birth_city = ?, childhood_nickname = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, lucky);
            pstmt.setString(2, city);
            pstmt.setString(3, nick);
            pstmt.setString(4, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void updateAdminPassword(String id, String newPassword) {
        String sql = "UPDATE admins SET password = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setString(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static Student getStudentByName(String name) {
        String sql = "SELECT * FROM students WHERE name COLLATE NOCASE = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Student s = new Student(rs.getString("id"), rs.getString("name"));
                s.password = rs.getString("password");
                s.course = rs.getString("course");
                s.email = rs.getString("email");
                s.mobile = rs.getString("mobile");
                s.createdAt = rs.getString("created_at");
                s.luckyNumber = rs.getString("lucky_number");
                s.birthCity = rs.getString("birth_city");
                s.childhoodNickname = rs.getString("childhood_nickname");
                try { s.profilePicture = rs.getString("profile_picture"); } catch (Exception ignored) {}
                return s;
            }
        } catch (SQLException e) {}
        return null;
    }

    public static Student getStudentByEmail(String email) {
        String sql = "SELECT * FROM students WHERE email COLLATE NOCASE = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Student s = new Student(rs.getString("id"), rs.getString("name"));
                s.password = rs.getString("password");
                s.course = rs.getString("course");
                s.email = rs.getString("email");
                s.mobile = rs.getString("mobile");
                s.createdAt = rs.getString("created_at");
                try { s.profilePicture = rs.getString("profile_picture"); } catch (Exception ignored) {}
                try { s.isDeleted = rs.getInt("is_deleted") == 1; } catch (Exception ignored) {}
                return s;
            }
        } catch (SQLException e) {}
        return null;
    }

    public static Admin getAdminByName(String name) {
        String sql = "SELECT * FROM admins WHERE name COLLATE NOCASE = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Admin a = new Admin();
                a.id = rs.getString("id");
                a.name = rs.getString("name");
                a.createdAt = rs.getString("created_at");
                a.password = rs.getString("password");
                a.luckyNumber = rs.getString("lucky_number");
                a.birthCity = rs.getString("birth_city");
                a.childhoodNickname = rs.getString("childhood_nickname");
                try { a.profilePicture = rs.getString("profile_picture"); } catch (Exception ignored) {}
                return a;
            }
        } catch (SQLException e) {}
        return null;
    }

    public static void setStudentSecurityQuestions(String id, String lucky, String city, String nick) {
        String sql = "UPDATE students SET lucky_number = ?, birth_city = ?, childhood_nickname = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, lucky);
            pstmt.setString(2, city);
            pstmt.setString(3, nick);
            pstmt.setString(4, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void updateStudentPassword(String id, String newPassword) {
        String sql = "UPDATE students SET password = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setString(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void updateStudentProfilePicture(String id, String base64Image) {
        String sql = "UPDATE students SET profile_picture = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, base64Image);
            pstmt.setString(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void updateAdminProfilePicture(String id, String base64Image) {
        String sql = "UPDATE admins SET profile_picture = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, base64Image);
            pstmt.setString(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }
    public static void updateTransactionStatus(int txId, String status) {
        String sql = "UPDATE transactions SET status = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, txId);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void updateRewardActiveStatus(int rewardId, boolean isActive) {
        String sql = "UPDATE rewards SET is_active = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, isActive ? 1 : 0);
            pstmt.setInt(2, rewardId);
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void updateStudentDetails(String id, String name, String studentId, String course, String email) {
        String sql = "UPDATE students SET name = ?, id = ?, course = ?, email = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, studentId);
            pstmt.setString(3, course);
            pstmt.setString(4, email);
            pstmt.setString(5, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
