import java.io.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
 // predefined credentials
 private HashMap<String, String> users = new HashMap<>();
 public void init() {
 users.put("anil", "anil123");
 users.put("bhavya", "bhavya123");
 users.put("admin", "admin123");
 }
 public void doPost(HttpServletRequest req, HttpServletResponse res)
 throws ServletException, IOException {
 String user = req.getParameter("user");
 String pass = req.getParameter("pass");
 if (users.containsKey(user) && users.get(user).equals(pass)) {
 res.sendRedirect("success.html");
 } else {
 res.sendRedirect("error.html");
 }
 }
}