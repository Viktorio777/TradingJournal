package bg.unwe.tradingjournal;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TestConnection {
    public static void main(String[] args) {
        String sql = "select count(*) as n from trades";
        try (Connection conn = Db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            rs.next();
            System.out.println("Connection works. Trades in database:" + rs.getInt("n"));
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}