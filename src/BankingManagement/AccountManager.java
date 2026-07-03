package BankingManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AccountManager {

    private Connection connection;
    private Scanner scanner;

    public AccountManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // ─────────────────────────────────────────
    // DEBIT MONEY
    // ─────────────────────────────────────────
    public void debit_money(long account_number) throws SQLException {
        scanner.nextLine(); // Clear \n left by scanner.nextInt() in menu

        System.out.print("Enter Amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // Clear \n after nextDouble

        System.out.print("Enter Security PIN: ");
        String security_pin = scanner.nextLine();

        try {
            connection.setAutoCommit(false);

            PreparedStatement pStatement = connection.prepareStatement(
                "SELECT * FROM accounts WHERE ACCOUNT_NUMBER=? AND SECURITY_PIN=?");
            pStatement.setLong(1, account_number);
            pStatement.setString(2, security_pin);
            ResultSet rSet = pStatement.executeQuery();

            if (rSet.next()) {
                double current_balance = rSet.getDouble("BALANCE");
                if (amount <= current_balance) {
                    PreparedStatement debitStmt = connection.prepareStatement(
                        "UPDATE accounts SET BALANCE = BALANCE - ? WHERE ACCOUNT_NUMBER=?");
                    debitStmt.setDouble(1, amount);
                    debitStmt.setLong(2, account_number);

                    if (debitStmt.executeUpdate() > 0) {
                        connection.commit();
                        System.out.println("Rs." + amount + " debited successfully!");
                    } else {
                        connection.rollback();
                        System.out.println("Transaction failed. Please try again.");
                    }
                } else {
                    connection.rollback();
                    System.out.println("Insufficient balance! Available: Rs." + current_balance);
                }
            } else {
                connection.rollback();
                System.out.println("Invalid Security PIN!");
            }

        } catch (Exception e) {
            System.out.println("Error during debit: " + e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.out.println("Rollback failed: " + rollbackEx.getMessage());
            }
        } finally {
            connection.setAutoCommit(true); // Always reset
        }
    }

    // ─────────────────────────────────────────
    // CREDIT MONEY
    // ─────────────────────────────────────────
    public void credit_money(long account_number) throws SQLException {
        scanner.nextLine(); // Clear \n left by scanner.nextInt() in menu

        System.out.print("Enter Amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // Clear \n after nextDouble

        System.out.print("Enter Security PIN: ");
        String security_pin = scanner.nextLine();

        try {
            connection.setAutoCommit(false);

            PreparedStatement pStatement = connection.prepareStatement(
                "SELECT * FROM accounts WHERE ACCOUNT_NUMBER=? AND SECURITY_PIN=?");
            pStatement.setLong(1, account_number);
            pStatement.setString(2, security_pin);
            ResultSet rSet = pStatement.executeQuery();

            if (rSet.next()) {
                PreparedStatement updateStmt = connection.prepareStatement(
                    "UPDATE accounts SET BALANCE = BALANCE + ? WHERE ACCOUNT_NUMBER=?");
                updateStmt.setDouble(1, amount);
                updateStmt.setLong(2, account_number);

                if (updateStmt.executeUpdate() > 0) {
                    connection.commit();
                    System.out.println("Rs." + amount + " credited successfully!");
                } else {
                    connection.rollback();
                    System.out.println("Transaction failed. Please try again.");
                }
            } else {
                connection.rollback();
                System.out.println("Invalid Security PIN!");
            }

        } catch (Exception e) {
            System.out.println("Error during credit: " + e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                System.out.println("Rollback failed: " + rollbackEx.getMessage());
            }
        } finally {
            connection.setAutoCommit(true); // Always reset
        }
    }

    // ─────────────────────────────────────────
    // TRANSFER MONEY — Fixed finally block
    // ─────────────────────────────────────────
    public void transfer_money(long sender_account_number) throws SQLException {
        scanner.nextLine(); // Clear \n left by scanner.nextInt() in menu

        System.out.print("Enter Receiver Account Number: ");
        long receiver_accountNo = scanner.nextLong();

        System.out.print("Enter Amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // Clear \n after nextDouble

        System.out.print("Enter Security PIN: ");
        String security_pin = scanner.nextLine();

        try {
            connection.setAutoCommit(false);

            if (sender_account_number == 0 || receiver_accountNo == 0) {
                System.out.println("Invalid account number!");
                return;
            }

            // ✅ Check sender's account and PIN
            PreparedStatement pStatement = connection.prepareStatement(
                "SELECT * FROM accounts WHERE ACCOUNT_NUMBER=? AND SECURITY_PIN=?");
            pStatement.setLong(1, sender_account_number);
            pStatement.setString(2, security_pin);
            ResultSet rSet = pStatement.executeQuery();

            if (rSet.next()) {
                double current_balance = rSet.getDouble("BALANCE");

                if (amount <= current_balance) {

                    // ✅ Check if RECEIVER account exists first
                    PreparedStatement checkReceiver = connection.prepareStatement(
                        "SELECT ACCOUNT_NUMBER FROM accounts WHERE ACCOUNT_NUMBER=?");
                    checkReceiver.setLong(1, receiver_accountNo);
                    ResultSet receiverResult = checkReceiver.executeQuery();

                    if (!receiverResult.next()) {
                        connection.rollback();
                        System.out.println("Receiver account does not exist!");
                        return;
                    }

                    PreparedStatement debitStmt = connection.prepareStatement(
                        "UPDATE accounts SET BALANCE = BALANCE - ? WHERE ACCOUNT_NUMBER=?");
                    PreparedStatement creditStmt = connection.prepareStatement(
                        "UPDATE accounts SET BALANCE = BALANCE + ? WHERE ACCOUNT_NUMBER=?");

                    debitStmt.setDouble(1, amount);
                    debitStmt.setLong(2, sender_account_number);

                    creditStmt.setDouble(1, amount);
                    creditStmt.setLong(2, receiver_accountNo);

                    int rowsDebited  = debitStmt.executeUpdate();
                    int rowsCredited = creditStmt.executeUpdate();

                    if (rowsDebited > 0 && rowsCredited > 0) {
                        connection.commit();
                        System.out.println("Rs." + amount + " transferred successfully!");
                    } else {
                        connection.rollback();
                        System.out.println("Transfer failed. Transaction rolled back.");
                    }

                } else {
                    connection.rollback();
                    System.out.println("Insufficient balance! Available: Rs." + current_balance);
                }
            } else {
                connection.rollback();
                System.out.println("Invalid Security PIN!");
            }

        } catch (Exception e) {
            System.out.println("Error during transfer: " + e.getMessage());
            try {
                connection.rollback(); // ✅ Safe rollback
            } catch (SQLException rollbackEx) {
                System.out.println("Rollback failed: " + rollbackEx.getMessage());
            }
        } finally {
            connection.setAutoCommit(true); // ✅ Bug 1 Fixed: always reset
        }
    }

    // ─────────────────────────────────────────
    // GET BALANCE — Fixed scanner consistency
    // ─────────────────────────────────────────
    public void getBalance(long account_number) {
        scanner.nextLine(); // ✅ Bug 2 Fixed: clear \n left by scanner.nextInt() in menu

        System.out.print("Enter Security PIN to verify: ");
        String security_pin = scanner.nextLine(); // ✅ Bug 3 Fixed: consistent nextLine

        try {
            PreparedStatement pStatement = connection.prepareStatement(
                "SELECT BALANCE FROM accounts WHERE ACCOUNT_NUMBER=? AND SECURITY_PIN=?");
            pStatement.setLong(1, account_number);
            pStatement.setString(2, security_pin);
            ResultSet rSet = pStatement.executeQuery();

            if (rSet.next()) {
                System.out.println("Current Balance: Rs." + rSet.getDouble("BALANCE"));
            } else {
                System.out.println("Invalid Security PIN!");
            }
        } catch (Exception e) {
            System.out.println("Error fetching balance: " + e.getMessage());
            e.printStackTrace();
        }
    }
}