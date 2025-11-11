import java.sql.*;
import java.io.*;

public class DB_MAN {
    String strDriver = "sun.jdbc.odbc.JdbcOdbcDriver";      // Access DB Driver
    String strURL = "jdbc:odbc:Automobile64";               // Access ODBC Driver
    
    Connection DB_con;              // DB Connection
    Statement DB_stmt;              // To store astatement for DB Connection
    ResultSet DB_rs;                // To store result of SQL Execution
    
    public void dbOpen( )  throws IOException {
        HG_ErrorMessage( );     // Korean language support for error message
        try {
            Class.forName(strDriver);                       // Load JDBC-ODBC bridge driver
            DB_con = DriverManager.getConnection(strURL);   // Setting DSN Properties in driver
            DB_stmt = DB_con.createStatement();             // To create statement for DB Connection
        } catch (Exception e) {
            System.out.println("SQLException : " + e.getMessage());
            System.out.println("SQLException : " + e.toString());
            e.printStackTrace();
        }
    }
    
    public void dbClose( )  throws IOException {
        try {
            DB_stmt.close();            // Exit Statement Connection
            DB_con.close();             // Exit DB Connection
        } catch (SQLException e) {
            System.out.println("SQLException : " + e.getMessage());
        }
    }
    
    public void HG_ErrorMessage()  throws UnsupportedEncodingException {
        try {
            //Korean language support for error message
            System.setOut(new java.io.PrintStream(System.out, true, "UTF-8"));
        } catch (java.io.UnsupportedEncodingException ex) {
            ex.printStackTrace();
        }
    }
}
