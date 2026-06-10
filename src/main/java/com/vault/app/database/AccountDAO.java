package com.vault.app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.vault.app.structures.Account;

public class AccountDAO {

    public boolean isExecutionValid(int rowsAffected) throws SQLException {
        if (rowsAffected > 1)
            throw new SQLException("Effort Failed. More than one row affected");
        else
            return rowsAffected == 1;
    }

    public boolean addAccount(int organization_id, String username, String password, String notes) throws SQLException {
        String sql = "INSERT INTO accounts (organization_id, username, password, notes) VALUES (?,?,?,?)";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, organization_id);
            preparedStatement.setString(2, username);
            preparedStatement.setString(3, password);
            preparedStatement.setString(4, notes);

            int rowsAffected = preparedStatement.executeUpdate();
            return isExecutionValid(rowsAffected);
        }
    }

    public boolean addAccount(Account account) throws SQLException {
        return addAccount(account.getOrgId(), account.getUsername(), account.getPassword(), account.getNote());
    }

    public List<Account> getAccounts() throws SQLException {
        String sql = "SELECT * FROM accounts";

        List<Account> accounts = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                accounts.add(new Account(
                        resultSet.getInt("id"),
                        resultSet.getInt("organization_id"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getString("notes")));
            }
        }

        return accounts;
    }

    public List<Account> getAccounts(int organization_id) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE organization_id = ?";

        List<Account> accounts = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, organization_id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    accounts.add(new Account(
                        resultSet.getInt("id"),
                        organization_id,
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getString("notes")));
                }
            }
        }

        return accounts;
    }

    public List<Account> getAccounts(String username) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE username = ?";

        List<Account> accounts = new ArrayList<>();

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);

            try(ResultSet resultSet = preparedStatement.executeQuery()){

                while(resultSet.next()) {
                    accounts.add(new Account(
                        resultSet.getInt("id"),
                        resultSet.getInt("organization_id"),
                        username,
                        resultSet.getString("password"),
                        resultSet.getString("notes")));
                }
            }
        }

        return accounts;
    }

    public Account getAccount(int id) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE id = ?";

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1, id);

            try(ResultSet resultSet = preparedStatement.executeQuery()){

                if (resultSet.next()) {
                    return new Account(
                        id,
                        resultSet.getInt("organization_id"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getString("notes"));
                }
            }
        }
        throw new SQLException("No Account Present with id "+id);
    }

    public boolean updateAccountPassword(int id, String newPassword) throws SQLException {
        String sql = "UPDATE accounts SET password = ? WHERE id = ?";

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, newPassword);
            preparedStatement.setInt(2, id);

            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        }
    }

    public boolean updateAccountNote(int id, String newNote) throws SQLException {
        String sql = "UPDATE accounts SET notes = ? WHERE id = ?";

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, newNote);
            preparedStatement.setInt(2, id);

            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        }
    }

    public boolean updateAccount(Account account) throws SQLException {
        String sql = "UPDATE accounts SET organization_id = ?, username = ?, password = ?, notes = ? WHERE id = ?";

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, account.getOrgId());
            preparedStatement.setString(2, account.getUsername());
            preparedStatement.setString(3, account.getPassword());
            preparedStatement.setString(4, account.getNote());
            preparedStatement.setInt(5, account.getId());

            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        }
    }

    public boolean deleteAccount(int id) throws SQLException {
        String sql = "DELETE FROM accounts WHERE id = ?";

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);

            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        }
    }

    public boolean deleteAccount(Account account) throws SQLException {
        return deleteAccount(account.getId());
    }

    public boolean deleteAccounts(int organization_id) throws SQLException{
        String sql = "DELETE FROM accounts WHERE organization_id = ?";

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, organization_id);

            int rowsAffected = preparedStatement.executeUpdate();

            return rowsAffected>0;
        }
    }

    public boolean deleteAccounts(String organizationName) throws SQLException {
        OrganizationDAO organizationDAO = new OrganizationDAO();
        return deleteAccounts(organizationDAO.getOrganizationId(organizationName));
    }
}
