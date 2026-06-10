package com.vault.app;

import com.vault.app.database.AccountDAO;
import com.vault.app.database.DatabaseConnection;
import com.vault.app.database.OrganizationDAO;
import com.vault.app.structures.Account;
import com.vault.app.structures.Organization;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class App { //Vibe Coded CLI

    private static final Scanner scanner = new Scanner(System.in);
    private static final OrganizationDAO orgDAO = new OrganizationDAO();
    private static final AccountDAO accountDAO = new AccountDAO();

    public static void main(String[] args) {
        System.out.println("Starting Vault Initialization...");
        
        // 1. Initialize the Database (Create tables if they don't exist)
        try {
            DatabaseConnection db = new DatabaseConnection();
            db.createTable();
            System.out.println("Database loaded successfully!");
        } catch (SQLException | IOException e) {
            System.err.println("Critical Error initializing database: " + e.getMessage());
            System.err.println("Make sure db/schema.sql exists. Exiting...");
            return;
        }

        // 2. Start the CLI Loop
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Select an option: ");
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        addOrganization();
                        break;
                    case "2":
                        viewOrganizations();
                        break;
                    case "3":
                        deleteOrganization();
                        break;
                    case "4":
                        addAccount();
                        break;
                    case "5":
                        viewAccountsForOrganization();
                        break;
                    case "6":
                        running = false;
                        System.out.println("Locking vault and shutting down. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please enter a number between 1 and 6.");
                }
            } catch (SQLException e) {
                // This prevents the whole app from crashing if the user types a bad ID or duplicate name
                System.out.println("\n[DATABASE ERROR]: " + e.getMessage());
            }
            System.out.println(); // Blank line for readability
        }
        
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("=================================");
        System.out.println("      🔐 SECURE VAULT CLI      ");
        System.out.println("=================================");
        System.out.println("1. Add a new Organization");
        System.out.println("2. View all Organizations");
        System.out.println("3. Delete an Organization (and its accounts)");
        System.out.println("4. Add an Account to an Organization");
        System.out.println("5. View Accounts for an Organization");
        System.out.println("6. Exit");
        System.out.println("=================================");
    }

    private static void addOrganization() throws SQLException {
        System.out.print("Enter new Organization name: ");
        String name = scanner.nextLine();
        
        if (orgDAO.addOrganization(name)) {
            System.out.println("✅ Organization '" + name + "' created successfully.");
        }
    }

    private static void viewOrganizations() throws SQLException {
        List<Organization> orgs = orgDAO.getOrganizations();
        if (orgs.isEmpty()) {
            System.out.println("No organizations found in the vault.");
            return;
        }
        
        System.out.println("--- Organizations ---");
        for (Organization org : orgs) {
            System.out.println("ID: " + org.getId() + " | Name: " + org.getName());
        }
    }

    private static void deleteOrganization() throws SQLException {
        System.out.print("Enter the exact name of the Organization to delete: ");
        String name = scanner.nextLine();
        
        // Thanks to your ON DELETE CASCADE update, this handles the accounts automatically!
        if (orgDAO.deleteOrganization(name)) {
            System.out.println("✅ Organization '" + name + "' and all related accounts were permanently deleted.");
        } else {
            System.out.println("❌ Could not find an organization named '" + name + "'.");
        }
    }

    private static void addAccount() throws SQLException {
        viewOrganizations();
        System.out.print("\nEnter the ID of the Organization for this account: ");
        int orgId = Integer.parseInt(scanner.nextLine());
        
        System.out.print("Enter Username/Email: ");
        String username = scanner.nextLine();
        
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        
        System.out.print("Enter Notes (optional): ");
        String notes = scanner.nextLine();
        
        if (accountDAO.addAccount(orgId, username, password, notes)) {
            System.out.println("✅ Account saved securely.");
        }
    }

    private static void viewAccountsForOrganization() throws SQLException {
        System.out.print("Enter Organization Name to view accounts: ");
        String orgName = scanner.nextLine();
        
        // Reusing your brilliant DRY methods
        int orgId = orgDAO.getOrganizationId(orgName); 
        List<Account> accounts = accountDAO.getAccounts(orgId);
        
        if (accounts.isEmpty()) {
            System.out.println("No accounts found for '" + orgName + "'.");
            return;
        }
        
        System.out.println("--- Accounts for " + orgName + " ---");
        for (Account acc : accounts) {
            System.out.println("Account ID: " + acc.getId());
            System.out.println("Username:   " + acc.getUsername());
            System.out.println("Password:   " + acc.getPassword());
            System.out.println("Notes:      " + acc.getNote());
            System.out.println("---------------------------------");
        }
    }
}