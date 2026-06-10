package com.vault.app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.vault.app.structures.Organization;

public class OrganizationDAO {

    public boolean isExecutionValid(int rowsAffected) throws SQLException {
        if (rowsAffected>1) throw new SQLException("Effort Failed. More than one row affected");
        else return rowsAffected==1; //even with rowsAff=0 it returns false
    }
    
    public boolean addOrganization(String name) throws SQLException {
        String sql = "INSERT INTO organizations (name) VALUES (?);";

        try (Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, name);
            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        } 
    }

    public boolean addOrganization(Organization organization) throws SQLException {
        return addOrganization(organization.getName());
    }

    public List<Organization> getOrganizations() throws SQLException {
        String sql = "SELECT * FROM organizations";

        List<Organization> organizations = new ArrayList<>();

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql);
        ResultSet resultSet = preparedStatement.executeQuery()){
            
            while(resultSet.next()){
                    organizations.add(new Organization(
                        resultSet.getInt("id"),
                        resultSet.getString("name")
                    ));
                }
            return organizations;
        }
    }

    public String getOrganizationName(int id) throws SQLException {
        String sql = "SELECT name FROM organizations WHERE id = ?";
        
        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setInt(1, id);
            try(ResultSet resultSet = preparedStatement.executeQuery()){
            
                if (resultSet.next()) {
                    return resultSet.getString("name");
                }
            }
        }
        
        throw new SQLException("No Organization Present with id "+id);
    }

    public Organization getOrganization(int id) throws SQLException {
        return new Organization(id, getOrganizationName(id));
    }

    public int getOrganizationId(String name) throws SQLException {
        String sql = "SELECT id FROM organizations WHERE name = ?";

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, name);

            try(ResultSet resultSet = preparedStatement.executeQuery()){
            
                if (resultSet.next()){
                    return resultSet.getInt("id");
                }
            }
        }

        throw new SQLException("No Organization Present with name "+name);
    }

    public Organization getOrganization(String name) throws SQLException {
        return new Organization(getOrganizationId(name), name);
    }

    public boolean updateOrganizationName(int id, String newName) throws SQLException {
        String sql = "UPDATE organizations SET name = ? WHERE id = ?";
        
        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, newName);
            preparedStatement.setInt(2, id);
            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        }
    }

    public boolean updateOrganizationName(String oldName, String newName) throws SQLException {
        String sql = "UPDATE organizations SET name = ? WHERE name = ?";

        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, newName);
            preparedStatement.setString(2, oldName);
            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        }
    }

    public boolean updateOrganizationName(Organization organization, String newName) throws SQLException {
        return updateOrganizationName(organization.getId(), newName);
    }

    public boolean deleteOrganization(int id) throws SQLException {
        String sql = "DELETE FROM organizations WHERE id = ?";
        
        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setInt(1, id);
            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        }
    }

    public boolean deleteOrganization(String name) throws SQLException {
        String sql = "DELETE FROM organizations WHERE name = ?";
        
        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, name);
            int rowsAffected = preparedStatement.executeUpdate();

            return isExecutionValid(rowsAffected);
        }
    }

    public boolean deleteOrganization(Organization organization) throws SQLException {
        return deleteOrganization(organization.getId());
    }

}
