package BankingManagement;

import java.awt.DefaultFocusTraversalPolicy;
import java.nio.channels.Pipe.SourceChannel;
import java.sql.Connection;
import java.text.BreakIterator;
import java.util.Scanner;

public class BankingApp {

	private static final String url ="jdbc:mysql://localhost:3306/banking_system";
	private static final String username= "root";
	private static final String pass= "";
	
	public static void main(String args[])
	{
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
		try {
			
			Connection connection= ConnectionFactory.getConnection();
			Scanner scanner= new Scanner(System.in);
			
			User user= new User(connection, scanner);
			Accounts accounts= new Accounts(connection, scanner);
			AccountManager accountManager= new  AccountManager(connection, scanner);
			
			String email;
			long account_number;
			
			while(true)
			{
				System.out.println("*** Welcome to Bankign System ***\n");
		
				System.out.println("1. Register");
				System.out.println("2. Login");
				System.out.println("3. Exit");
				
				System.out.println("Enter your chocie: ");
				int chocie= scanner.nextInt();
				
				switch(chocie)
				{

				case 1:
					user.register();
					break;
					
					
				case 2: 
					email = user.login();
					
					if(email != null)
					{
						System.out.println();
						System.out.println("User Logged In!");
						
						if(!accounts.account_exist(email)) 
						{
							System.out.println();
							System.out.println("1. Open a new bank account.");
							System.out.println("2. Exit");
							
							if(scanner.nextInt() == 1)
							{
								account_number= accounts.open_account(email);
								System.out.println("Account created successfully....");
								System.out.println("Your Accoutn number is: "+account_number); //new account_number returned by open_account method.
							}
							else {
								break;
							}
						}
						
					
						account_number= accounts.getAccount_number(email); //retrieved account_number to show below menu if user already exist.
						
						int choice2= 0;
						while(choice2 != 5)
						{
							System.out.println();
							System.out.println("1. Debit Money");
							System.out.println("2. Credit Money");
							System.out.println("3. Transfer Money");
							System.out.println("4. Check Balance");
							System.out.println("5. Log out");
							
							choice2= scanner.nextInt();
							
							switch(choice2)
							{
							case 1:
								accountManager.debit_money(account_number);
								break;
								
							case 2:
								accountManager.credit_money(account_number);
								break;
								
							case 3:
								accountManager.transfer_money(account_number);
								break;
								
							case 4: 
								accountManager.getBalance(account_number);
								break;
								
							case 5: 
								break;
								
							default:
								System.out.println("Error: Enter valid choice");
								break;
							}
							
							
						
						
						}
					}
				
					else {
						System.out.println("Incorrect Email or Password");
					}
					break;
				case 3:
					System.out.println("Thank you for using Banking System");
					System.out.println("Exiting system...");
					return;
					
				default:
					System.out.println("Enter valid choice");
					break;
				}
				
			}
			
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
