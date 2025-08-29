package com.example.web;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;

public class CreateTableServlet extends HttpServlet {

    private DataSource getDataSource() throws NamingException {
        InitialContext ctx = new InitialContext();
        return (DataSource) ctx.lookup("java:comp/env/jdbc/mydatasource");
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String tableName = req.getParameter("tableName");

        try (Connection conn = getDataSource().getConnection();
             Statement stmt = conn.createStatement()) {

            String createSQL = "CREATE TABLE " + tableName + " (id INT PRIMARY KEY, name VARCHAR(50))";
            stmt.executeUpdate(createSQL);

            stmt.executeUpdate("INSERT INTO " + tableName + " VALUES (1, 'Alice')");
            stmt.executeUpdate("INSERT INTO " + tableName + " VALUES (2, 'Bob')");
            stmt.executeUpdate("INSERT INTO " + tableName + " VALUES (3, 'Charlie')");

            resp.getWriter().println("<h3>Table " + tableName + " created with 3 rows inserted.</h3>");
            resp.getWriter().println("<a href='display'>View Tables</a>");

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
