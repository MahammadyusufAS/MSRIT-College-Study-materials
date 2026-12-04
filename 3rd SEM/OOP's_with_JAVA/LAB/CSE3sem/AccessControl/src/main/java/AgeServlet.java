import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
@WebServlet("/AgeServlet")

public class AgeServlet extends HttpServlet {
 public void doPost(HttpServletRequest req, HttpServletResponse res)
 throws ServletException, IOException {
 res.setContentType("text/html");
 PrintWriter out = res.getWriter();
 String name = req.getParameter("name");
 int age = Integer.parseInt(req.getParameter("age"));
 if (age < 18) {
 out.println("<h2>Hello " + name
 + ", you are not authorized to visit this site.</h2>");
 } else {
 out.println("<h2>Welcome to this site, " + name + ".</h2>");
 }
 }
}