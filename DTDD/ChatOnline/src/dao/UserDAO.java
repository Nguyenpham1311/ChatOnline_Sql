package dao;

import db.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import db.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
public class UserDAO {

    // Model đúng theo ChatServerSocket đang dùng
    public static class UserRow {
        public int id;
        public String username;
        public String email;
        public String role;          // USER / ADMIN
        public Timestamp lastSeen;
        public Timestamp createdAt;
        public boolean online;       // true nếu id nằm trong onlineIds
    }

    // ================== AUTH ==================

    // password plain
    public UserRow login(String username, String password) throws Exception {
        String sql = """
                SELECT id, username, email, role, last_seen, created_at
                FROM USERS
                WHERE username=? AND password=?
                """;
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        }
        return null;
    }

    public boolean usernameExists(String username) throws Exception {
        String sql = "SELECT 1 FROM USERS WHERE username=?";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int register(String username, String password, String email) throws Exception {
        String sql = """
                INSERT INTO USERS(username, password, email, role, created_at, last_seen)
                VALUES(?, ?, ?, 'USER', GETDATE(), GETDATE())
                """;
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, email);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    // ================== ONLINE / LIST ==================

    // Hàm ChatServerSocket đang gọi
    public List<UserRow> listAll(List<Integer> onlineIds) throws Exception {
        String sql = """
                SELECT id, username, email, role, last_seen, created_at
                FROM USERS
                ORDER BY username
                """;

        HashSet<Integer> setOnline = new HashSet<>(onlineIds);

        List<UserRow> list = new ArrayList<>();
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                UserRow u = mapUser(rs);
                u.online = setOnline.contains(u.id);
                list.add(u);
            }
        }
        return list;
    }

    // Cho admin list (hiện giống listAll, để tách riêng)
    public List<UserRow> adminList(List<Integer> onlineIds) throws Exception {
        return listAll(onlineIds);
    }

    // ChatServerSocket đang gọi touchLastSeen
    public void touchLastSeen(int userId) throws Exception {
        String sql = "UPDATE USERS SET last_seen=GETDATE() WHERE id=?";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    // ================== ADMIN DELETE ==================

    public void deleteUser(int userId) throws Exception {
        // không cascade thì phải xóa message trước
        String delMsg = "DELETE FROM MESSAGES WHERE sender_id=? OR receiver_id=?";
        String delUser = "DELETE FROM USERS WHERE id=?";

        try (Connection c = DbConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps1 = c.prepareStatement(delMsg);
                 PreparedStatement ps2 = c.prepareStatement(delUser)) {

                ps1.setInt(1, userId);
                ps1.setInt(2, userId);
                ps1.executeUpdate();

                ps2.setInt(1, userId);
                ps2.executeUpdate();

                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    // ================== helper ==================

    private UserRow mapUser(ResultSet rs) throws SQLException {
        UserRow u = new UserRow();
        u.id = rs.getInt("id");
        u.username = rs.getString("username");
        u.email = rs.getString("email");
        u.role = rs.getString("role");
        u.lastSeen = rs.getTimestamp("last_seen");
        u.createdAt = rs.getTimestamp("created_at");
        u.online = false;
        return u;
    }
}
