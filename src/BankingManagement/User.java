package BankingManagement;

import java.security.PublicKey;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class User {
	
	private Connection connection;
	
	private Scanner scanner;
	
	public User(Connection connection, Scanner scanner)
	{
		this.connection= connection;
		this.scanner= scanner;
		
	}

	public void register()
	{
		scanner.nextLine();
		
		System.out.println("Full Name: ");
		String fullnameString= scanner.nextLine();
		
		System.out.println("Email: ");
		String email = scanner.nextLine();
		
		System.out.println("Password: ");
		String password = scanner.nextLine();
		
		if(user_exist(email))
		{
			System.out.println("User Already Exist for this email address !");
			return;
		}
		String register_user= "insert into user(FULLNAME, EMAIL, PASSWORD) values (?,?,?)";
		
		try {
			
			PreparedStatement pStatement = connection.prepareStatement(register_user);
			pStatement.setString(1, fullnameString);
			pStatement.setString(2, email);
			pStatement.setString(3, password);
			
			int affectedrows= pStatement.executeUpdate();
			
			if(affectedrows > 0)
			{
				System.out.println("Registration Successfull !");
			}
			else {
				System.out.println("Error: Registration failed");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	
		
	}
	
	public String login()
	{
		
		scanner.nextLine();
		
		System.out.println("Email: ");
		String email = scanner.nextLine();
		
		System.out.println("Password: ");
		String password = scanner.nextLine();
		
		String loginuser= "select * from user where EMAIL=? AND PASSWORD=?";
		
		try {
			PreparedStatement pStatement = connection.prepareStatement(loginuser);
			pStatement.setString(1, email);
			pStatement.setString(2, password);
			ResultSet rSet = pStatement.executeQuery();
			

			if(rSet.next())
			{
				return email;
				
			}
			else {
				return null;
				
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}//login
	
	public boolean user_exist(String email)
	{
		String query= "select * from user where EMAIL=?";
		
		try {
			
			PreparedStatement pStatement=connection.prepareStatement(query);
			pStatement.setString(1, email);
			ResultSet resultSet= pStatement.executeQuery();
			
			if(resultSet.next())
			{
				return true;
			}
			else {
				return false;
			}
			
		} catch (Exception e ) {
			e.printStackTrace();
		}
		return false;
	}
	
	
}
