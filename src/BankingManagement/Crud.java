package BankingManagement;

import java.io.FileInputStream;
import java.nio.channels.Pipe.SourceChannel;
import java.security.PrivateKey;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Properties;



public class Crud {

	public Crud()
	{
		createTable();
		
	}
	
	public void createTable()
	{
		Connection connection =null ;
	    PreparedStatement ps1 = null;
	    PreparedStatement ps2 = null;
		
		try {
			
			 final String url ="jdbc:mysql://localhost:3306/banking_system";
			 final String username= "root";
			 final String pass= "";
			 
			 connection = DriverManager.getConnection(url, username, pass);
		
			 String sql =
					    "CREATE TABLE IF NOT EXISTS user(" +
					    "FULLNAME VARCHAR(255) NOT NULL," +
					    "EMAIL VARCHAR(255) PRIMARY KEY," +
					    "PASSWORD VARCHAR(255) NOT NULL" +
					    ");";
			 
			 String sql1 =
					    "CREATE TABLE IF NOT EXISTS accounts(" +
					    "ACCOUNT_NUMBER BIGINT PRIMARY KEY," +
					    "FULL_NAME VARCHAR(255) NOT NULL," +
					    "EMAIL VARCHAR(255) NOT NULL UNIQUE," +
					    "BALANCE DECIMAL(10,2) NOT NULL," +
					    "SECURITY_PIN CHAR(4) NOT NULL" +
					    ");";
			 ps1= connection.prepareStatement(sql);
			 ps2 = connection.prepareStatement(sql1);
			 boolean execute= ps1.execute();
			 boolean execute1= ps2.execute();
			 
			 System.out.println("User and Account table created successfully....");
			 
		} catch (Exception e) {
			
			
			e.printStackTrace();
		}
		finally {
			
			 try {
		            if(ps1 != null) ps1.close();
		            if(ps2 != null) ps2.close();
		            if(connection != null) connection.close();
		        } catch (Exception e) {
		            e.printStackTrace();
		        }
			
		}
	}
}
