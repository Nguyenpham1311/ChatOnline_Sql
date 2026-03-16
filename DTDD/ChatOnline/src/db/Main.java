package db;//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection c = DbConnection.getConnection()) {
            System.out.println("✅ KẾT NỐI SQL SERVER THÀNH CÔNG");
        } catch (Exception e) {
            System.out.println("❌ KẾT NỐI THẤT BẠI");
            e.printStackTrace();
        }
    }
}
