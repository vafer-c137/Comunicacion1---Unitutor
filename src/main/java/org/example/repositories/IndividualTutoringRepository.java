package org.example.repositories;

import org.example.config.DatabaseConnection;
import org.example.models.IndividualTutoring;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IndividualTutoringRepository {

    public static boolean cancelIndividual(int tutoringId, int idStudent){
        String deleteSql = "DELETE FROM INSCRIPCIONES_TUTORIAS_INDIVIDUALES WHERE Estudiante_ID = ? AND TutoriaIndividual_ID = ?";
        String updateSql = "UPDATE TUTORIAS_INDIVIDUALES SET Estado = 1 WHERE TutoriaIndividual_ID = ?";
        System.out.println("Processing cancellation");
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement delete = conn.prepareStatement(deleteSql);
                 PreparedStatement update = conn.prepareStatement(updateSql)) {
                delete.setInt(1, idStudent);
                delete.setInt(2, tutoringId);
                if (delete.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("The student is not enrolled in tutoring " + tutoringId + ".");
                    return false;
                }
                update.setInt(1, tutoringId);
                update.executeUpdate();
                conn.commit();
                System.out.println("Tutoring " + tutoringId + " canceled and marked as available successfully.");
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error in: " + e.getMessage());
            return false;
        }
    }

    public static List<IndividualTutoring> getIndividualTutoring(int studentID){
        List<IndividualTutoring> tutorings = new ArrayList<>();
        String sql = "SELECT t.TutoriaIndividual_ID, t.NombreTutor, t.Materia_ID, t.Fecha, t.Estado, t.Tipo " +
                "FROM TUTORIAS_INDIVIDUALES t " +
                "INNER JOIN INSCRIPCIONES_TUTORIAS_INDIVIDUALES i " +
                "ON t.TutoriaIndividual_ID = i.TutoriaIndividual_ID " +
                "WHERE i.Estudiante_ID = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentID);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("TutoriaIndividual_ID");
                    String tutor = rs.getString("NombreTutor");
                    String date = rs.getString("Fecha");
                    int subject = rs.getInt("Materia_ID");
                    boolean statusBoolean = rs.getBoolean("Estado");
                    String type = rs.getString("Tipo");
                    IndividualTutoring tutoring = new IndividualTutoring(id, tutor, date, subject, statusBoolean, type);
                    tutorings.add(tutoring);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error when obtaining student tutorings: " + e.getMessage());
        }
        return tutorings;
    }

    public static List<IndividualTutoring> getAllAvailableTutorings(){
        List<IndividualTutoring> tutorings = new ArrayList<>();
        String sql = "SELECT * FROM TUTORIAS_INDIVIDUALES WHERE Fecha >= NOW() ORDER BY Fecha";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("TutoriaIndividual_ID");
                    String tutor = rs.getString("NombreTutor");
                    String date = rs.getString("Fecha");
                    int subject = rs.getInt("Materia_ID");
                    boolean statusBoolean = rs.getBoolean("Estado");
                    String type = rs.getString("Tipo");
                    if (statusBoolean){
                        IndividualTutoring tutoring = new IndividualTutoring(id, tutor, date, subject, statusBoolean, type);
                        tutorings.add(tutoring);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error when obtaining student tutorings: " + e.getMessage());
        }
        return tutorings;
    }

    public static boolean enrollTutoring(int idTutoring, int idStudent){
        String updateSql = "UPDATE TUTORIAS_INDIVIDUALES SET Estado = 0 WHERE TutoriaIndividual_ID = ? AND Estado = 1";
        String insertSql = "INSERT INTO INSCRIPCIONES_TUTORIAS_INDIVIDUALES (TutoriaIndividual_ID, Estudiante_ID) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement update = conn.prepareStatement(updateSql);
                 PreparedStatement insert = conn.prepareStatement(insertSql)) {
                update.setInt(1, idTutoring);
                if (update.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Tutoring " + idTutoring + " does not exist or is already taken.");
                    return false;
                }
                insert.setInt(1, idTutoring);
                insert.setInt(2, idStudent);
                insert.executeUpdate();
                conn.commit();
                System.out.println("The student successfully enrolled in the tutoring program.");
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error in:: " + e.getMessage());
            return false;
        }
    }

    public static List<IndividualTutoring> searchIndividualTutorings(int subjectId) {
        if (!subjectExists(subjectId)) {
            throw new IllegalArgumentException("Subject with ID " + subjectId + " does not exist");
        }

        String sql = """
            SELECT
                ti.TutoriaIndividual_ID,
                ti.NombreTutor,
                ti.Materia_ID,
                ti.Fecha,
                ti.Estado,
                ti.tipo
            FROM TUTORIAS_INDIVIDUALES ti
            WHERE ti.Materia_ID = ? AND ti.Estado = 0
            """;

        List<IndividualTutoring> tutorings = new ArrayList<>();

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("TutoriaIndividual_ID");
                String tutorName = rs.getString("NombreTutor");
                int matId = rs.getInt("Materia_ID");
                String date = rs.getString("Fecha");
                boolean available = rs.getInt("Estado") == 0;
                String type = rs.getString("tipo");

                tutorings.add(new IndividualTutoring(id, tutorName, date, matId, available, type));
            }
        } catch (SQLException e) {
            System.err.println("Error querying individual tutorings: " + e.getMessage());
            throw new RuntimeException("Error retrieving individual tutorings", e);
        }

        return tutorings;
    }

    private static boolean subjectExists(int subjectId) {
        String sql = "SELECT COUNT(*) FROM MATERIAS WHERE Materia_ID = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking subject existence: " + e.getMessage());
        }
        return false;
    }

    public static List<IndividualTutoring> searchIndividualTutoringsByDate(String inputDate) {
        List<IndividualTutoring> tutorings = new ArrayList<>();

        String sql = """
            SELECT 
                TutoriaIndividual_ID, 
                NombreTutor, 
                Materia_ID, 
                Fecha, 
                Estado, 
                Tipo 
            FROM TUTORIAS_INDIVIDUALES 
            WHERE DATE(Fecha) = ? AND Estado = 1
            """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Format YYYY-MM-DD
            ps.setString(1, inputDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("TutoriaIndividual_ID");
                    String tutorName = rs.getString("NombreTutor");
                    String date = rs.getString("Fecha");
                    int matId = rs.getInt("Materia_ID");
                    boolean available = rs.getBoolean("Estado");
                    String type = rs.getString("Tipo");

                    tutorings.add(new IndividualTutoring(id, tutorName, date, matId, available, type));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching for individual tutoring sessions by date: " + e.getMessage());
        }

        if (tutorings.isEmpty()) {
            System.out.println("No individual tutoring sessions are available for the entered date: " + inputDate);
        }

        return tutorings;
    }
}
