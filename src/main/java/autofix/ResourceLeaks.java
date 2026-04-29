package autofix;

import java.io.*;
import java.sql.*;
import java.util.*;

public class ResourceLeaks {

    // Resource never closed — connection leak
    public void connectToDatabase(String url) throws SQLException {
        Connection conn = DriverManager.getConnection(url);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM users");
        while (rs.next()) {
            System.out.println(rs.getString("name"));
        }
        // No close() — leaks connection, statement, and result set
    }

    // InputStream opened but never closed on exception path
    public String readFile(String path) throws IOException {
        FileInputStream fis = new FileInputStream(path);
        byte[] data = new byte[fis.available()];
        fis.read(data);
        fis.close();
        return new String(data);
        // If fis.read() throws, fis is never closed
    }

    // Catches Exception too broadly, swallows root cause
    public int parseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            // Swallows NumberFormatException silently
            return -1;
        }
    }

    // NullPointerException risk — no null check before use
    public String getUserEmail(Map<String, String> users, String userId) {
        String user = users.get(userId);
        return user.toLowerCase();  // NPE if userId not in map
    }

    // String comparison using == instead of equals()
    public boolean isAdmin(String role) {
        return role == "admin";  // Reference comparison, always false for non-interned strings
    }

    // Mutable object returned from getter — breaks encapsulation
    private List<String> permissions = new ArrayList<>();

    public List<String> getPermissions() {
        return permissions;  // Caller can mutate internal state
    }

    // Empty catch block hides errors completely
    public void writeLog(String message) {
        try {
            FileWriter fw = new FileWriter("log.txt", true);
            fw.write(message);
            fw.close();
        } catch (IOException e) {
            // Silent failure — no logging, no rethrow
        }
    }
}
