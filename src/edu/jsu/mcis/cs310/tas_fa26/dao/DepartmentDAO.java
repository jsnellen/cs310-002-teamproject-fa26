package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Department;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DepartmentDAO {

    private final DAOFactory daoFactory;

    public DepartmentDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Department find(int id) {

        Department department = null;

        Connection conn = daoFactory.getConnection();

        String query = "SELECT id, description, terminalid FROM department WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    int departmentId = rs.getInt("id");
                    String description = rs.getString("description");
                    int terminalid = rs.getInt("terminalid");

                    department = new Department(departmentId, description, terminalid);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return department;
    }
}
