package dao;

import db.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO {

    public static class MsgRow {
        public int id;
        public int senderId;
        public int receiverId;
        public String content;
        public Timestamp createdAt;
    }

    public int insert(int senderId, int receiverId, String contentB64) throws Exception {
        String sql = """
                INSERT INTO MESSAGES(sender_id, receiver_id, content, created_at)
                VALUES(?, ?, ?, GETDATE())
                """;

        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setString(3, contentB64);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }

        return -1;
    }

    public List<MsgRow> history(int me, int peer, int top) throws Exception {

        String sql = """
                SELECT TOP (?) id, sender_id, receiver_id, content, created_at
                FROM MESSAGES
                WHERE (sender_id=? AND receiver_id=?) OR (sender_id=? AND receiver_id=?)
                ORDER BY id ASC
                """;

        List<MsgRow> list = new ArrayList<>();

        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, top);
            ps.setInt(2, me);
            ps.setInt(3, peer);
            ps.setInt(4, peer);
            ps.setInt(5, me);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    MsgRow r = new MsgRow();

                    r.id = rs.getInt("id");
                    r.senderId = rs.getInt("sender_id");
                    r.receiverId = rs.getInt("receiver_id");
                    r.content = rs.getString("content");
                    r.createdAt = rs.getTimestamp("created_at");

                    list.add(r);
                }
            }
        }

        return list;
    }



    public void update(int id,String content) throws Exception{

        String sql = "UPDATE MESSAGES SET content=? WHERE id=?";

        try(Connection c = DbConnection.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){

            ps.setString(1,content);
            ps.setInt(2,id);

            ps.executeUpdate();
        }
    }

    public void delete(int id) throws Exception{

        String sql = "DELETE FROM MESSAGES WHERE id=?";

        try(Connection c = DbConnection.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){

            ps.setInt(1,id);

            ps.executeUpdate();
        }
    }

}