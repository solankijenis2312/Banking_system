package BankingManagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionFactory {

	public static final String URL= "jdbc:mysql://localhost:3306/banking_system";
	public static final String USERNAME= "root";
	public static final String PASS= "";
	
	public static Connection getConnection() 
	{
		Connection c = null;
		
		try {
			 c= DriverManager.getConnection(URL, USERNAME, PASS);
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		
		return c;
	}
	
	public static void close(AutoCloseable resource)
	{
		try
		{
			if(resource != null)
			{
				resource.close();
			}
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	
	
}
