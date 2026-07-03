package BankingManagement;


import java.security.KeyStore.ProtectionParameter;
import java.security.interfaces.RSAKey;
import java.sql.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.IllegalFormatCodePointException;
import java.util.Random;
import java.util.Scanner;

import javax.management.RuntimeErrorException;






public class Accounts {

	private Connection connection;
	
	private Scanner scanner;
	
	public Accounts(Connection connection, Scanner scanner)
	{
		this.connection= connection;
		this.scanner= scanner;
		
	}
	
	public long open_account(String email)
	{
	    if(!account_exist(email))
	    {
	        String open_account_query =
	            "INSERT INTO accounts(ACCOUNT_NUMBER, FULL_NAME, EMAIL, BALANCE, SECURITY_PIN) VALUES(?,?,?,?,?)";

	        scanner.nextLine();

	        System.out.print("Enter Full Name: ");
	        String full_name = scanner.nextLine();

	        System.out.print("Enter Initial Amount: ");
	        double balance = scanner.nextDouble();
	        scanner.nextLine();

	        System.out.print("Enter Security PIN: ");
	        String security_pin = scanner.nextLine();

	        try
	        {
	            long account_number = generateAccountNo(); //HERE generate new account no.

	            PreparedStatement ps = connection.prepareStatement(open_account_query);

	            ps.setLong(1, account_number);
	            ps.setString(2, full_name);
	            ps.setString(3, email);
	            ps.setDouble(4, balance);
	            ps.setString(5, security_pin);

	            int rowsAffected = ps.executeUpdate();

	            if(rowsAffected > 0)
	            {
	                System.out.println("Account Created Successfully!");
	                System.out.println("Account Number: " + account_number);

	                return account_number;
	            }
	            else
	            {
	                throw new RuntimeException("Account Creation Failed!");
	            }
	        }
	        catch(SQLException e)
	        {
	            e.printStackTrace();
	        }
	    }
	    else {
	    	throw new RuntimeException("Account Already Exists!");
		}
	    
		return 0;

	    
	}
	
	private long generateAccountNo() {
	    Random random = new Random();
	    boolean exists = true;
	    long newAccountNo = 0;

	    // Keep generating until we find a number that doesn't exist
	    while (exists) {
	        // Generates a random number between 10000000 and 99999999
	        newAccountNo = 10000000 + random.nextInt(90000000);
	        
	        try {
	            // Check if this number already exists in your 'accounts' table
	            PreparedStatement pstmt = connection.prepareStatement("SELECT ACCOUNT_NUMBER FROM accounts WHERE ACCOUNT_NUMBER = ?");
	            pstmt.setLong(1, newAccountNo);
	            ResultSet rs = pstmt.executeQuery();
	            
	            if (!rs.next()) {
	                exists = false; // Found a unique number!
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	    return newAccountNo;
	}
	
	
	public long getAccount_number(String email)
	{
		String queryString= "select ACCOUNT_NUMBER FROM accounts where EMAIL=?";
		
		try {
			
			PreparedStatement pStatement= connection.prepareStatement(queryString);
			pStatement.setString(1, email);
			ResultSet resultSet= pStatement.executeQuery();
			
			if(resultSet.next())
			{
				return resultSet.getLong("ACCOUNT_NUMBER");
			
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Account Number Doesn't exist !");
			
		}
		return 0;
		
		
	}
	
	public boolean account_exist(String email)
	{
		String queryString = "select ACCOUNT_NUMBER from accounts where EMAIL= ?";
		
		try {
			
			PreparedStatement pStatement= connection.prepareStatement(queryString);
			pStatement.setString(1, email);
			ResultSet rSet= pStatement.executeQuery();
			
			if(rSet.next())
			{
				return true;
			}
			else {
				return false;
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
}
