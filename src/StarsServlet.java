import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;


// This is called in the javascript AJAX method referring to the URL "/api/stars"
// This is a branch
@WebServlet(name = "StarsServlet", urlPatterns = "/api/stars")
public class StarsServlet extends HttpServlet {
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            // The specification for this is in WebContent > META-INF > context.xml
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedbexample");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json"); // Let the client know the response will be JSON
        PrintWriter out = response.getWriter();

        // Always use try blocks so that these resources get closed automatically
        try (Connection connection = dataSource.getConnection()) {

            try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("SELECT * FROM stars")) {

                JsonArray jsonArray = new JsonArray();

                // Iterate through each row of resultSet
                while (resultSet.next()) {
                    String star_id = resultSet.getString("id");
                    String star_name = resultSet.getString("name");
                    String star_dob = resultSet.getString("birthYear");

                    // Create a JsonObject based on the data we retrieve from resultSet
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("star_id", star_id);
                    jsonObject.addProperty("star_name", star_name);
                    jsonObject.addProperty("star_dob", star_dob);

                    jsonArray.add(jsonObject);
                }
                // Log to localhost log
                request.getServletContext().log("getting " + jsonArray.size() + " results");
                // Write JSON string to output
                out.write(jsonArray.toString());
                // Set response status to 200 (OK)
                response.setStatus(200);
            }
        } catch (Exception e) {
            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}
