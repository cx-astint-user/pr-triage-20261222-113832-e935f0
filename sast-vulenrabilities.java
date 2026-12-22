import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Vulnerable extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String userName = request.getParameter("userName");
        String command = request.getParameter("command");
        // Allowlist: the user input only selects one of the fixed, hardcoded commands.
        // The user-supplied string itself is never passed to the OS.
        String allowedCommand;
        if ("date".equals(command)) {
            allowedCommand = "date";
        } else if ("uptime".equals(command)) {
            allowedCommand = "uptime";
        } else if ("whoami".equals(command)) {
            allowedCommand = "whoami";
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported command");
            return;
        }
        new ProcessBuilder(allowedCommand).start();
        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost/app");
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery("SELECT * FROM users WHERE name = '" + userName + "'");
            response.getWriter().println("Hello " + userName + result.getString(1));
        } catch (Exception e) {
            response.getWriter().println(e.getMessage());
        }
    }
}
