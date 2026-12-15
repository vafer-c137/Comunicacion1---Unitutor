package org.example.repositories;

import org.example.config.DatabaseConnection;
import org.example.models.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubjectRepository {

    public static List<Subject> getAll() {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT Materia_ID, Nombre, Carrera FROM MATERIAS ORDER BY Nombre";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                subjects.add(new Subject(rs.getInt("Materia_ID"), rs.getString("Nombre"), rs.getString("Carrera")));
            }
        } catch (SQLException e) {
            System.out.println("Error when obtaining subjects: " + e.getMessage());
        }
        return subjects;
    }
}
