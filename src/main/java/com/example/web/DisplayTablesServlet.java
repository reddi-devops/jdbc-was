package com.example.web;

import javax.naming.InitialContext;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class DisplayTablesServlet extends HttpServlet {

    private DataSource getDataSource() throws Exception {
        return (DataSource) new InitialContext().lookup("java:comp/env/jdbc/mydatasource");
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String deleteTable = req.getParameter("delete");
        try (Connection conn = getDataSource().getConnection();
             Statement stmt = conn.createStatement();
             PrintWriter out = resp.getWriter()) {

            resp.setContentType("text/html");

            if (deleteTable != null) {
                stmt.executeUpdate("DROP TABLE " + deleteTable);
                out.println("<h3>Table " + deleteTable + " deleted successfully.</h3>");
            }

            DatabaseMetaData meta = conn.getMetaData();
            ResultSet rs = meta.getTables(null, null, "%", new String[]{"TABLE"});

            out.println("<h2>Tables in Database</h2>");
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                out.println("<h3>" + tableName + "</h3>");
                ResultSet rs2 = stmt.executeQuery("SELECT * FROM " + tableName);
                out.println("<table border='1'>");
                ResultSetMetaData md = rs2.getMetaData();
                int cols = md.getColumnCount();

                out.println("<tr>");
                for (int i = 1; i <= cols; i++) {
                    out.println("<th>" + md.getColumnName(i) + "</th>");
                }
                out.println("</tr>");

                while (rs2.next()) {
                    out.println("<tr>");
                    for (int i = 1; i <= cols; i++) {
                        out.println("<td>" + rs2.getString(i) + "</td>");
                    }
                    out.println("</tr>");
                }
                out.println("</table>");
                out.println("<a href='display?delete=" + tableName + "'>Delete this table</a><br/><br/>");
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
